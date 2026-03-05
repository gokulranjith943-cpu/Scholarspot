package com.scholarspot.controller;

import com.scholarspot.dto.AuthDTO;
import com.scholarspot.model.*;
import com.scholarspot.repository.*;
import com.scholarspot.service.MLService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    @Autowired
    private ApplicationRepository applicationRepository;
    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private ScholarshipRepository scholarshipRepository;
    @Autowired
    private MLService mlService;
    @Autowired
    private NotificationRepository notificationRepository;

    @PostMapping
    public ResponseEntity<?> apply(@AuthenticationPrincipal User user,
            @RequestBody AuthDTO.ApplicationRequest req) {
        Student student = studentRepository.findByUser(user).orElseThrow();
        Scholarship scholarship = scholarshipRepository.findById(req.getScholarshipId()).orElseThrow();

        Map<String, Object> prediction = mlService.predict(student, scholarship);

        Application app = Application.builder()
                .student(student).scholarship(scholarship)
                .status(Application.Status.SUBMITTED)
                .matchScore(((Number) prediction.get("matchPercentage")).doubleValue())
                .rankingScore(((Number) prediction.get("rankingScore")).doubleValue())
                .selectionProbability(((Number) prediction.get("selectionProbability")).doubleValue())
                .build();
        applicationRepository.save(app);

        notificationRepository.save(Notification.builder()
                .user(user).title("Application Submitted")
                .message("Your application for \"" + scholarship.getName() + "\" has been submitted.")
                .type("APPLICATION").build());

        return ResponseEntity.ok(Map.of("id", app.getId(), "status", app.getStatus(),
                "matchScore", app.getMatchScore(), "rankingScore", app.getRankingScore(),
                "selectionProbability", app.getSelectionProbability()));
    }

    @GetMapping
    public ResponseEntity<?> myApplications(@AuthenticationPrincipal User user) {
        Student student = studentRepository.findByUser(user).orElseThrow();
        return ResponseEntity.ok(applicationRepository.findByStudentId(student.getId()));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> req) {
        return applicationRepository.findById(id).map(app -> {
            app.setStatus(Application.Status.valueOf(req.get("status")));
            applicationRepository.save(app);

            String type = app.getStatus() == Application.Status.APPROVED ? "APPROVAL" : "REJECTION";
            notificationRepository.save(Notification.builder()
                    .user(app.getStudent().getUser())
                    .title("Application " + app.getStatus())
                    .message("Your application for \"" + app.getScholarship().getName() + "\" has been "
                            + app.getStatus().name().toLowerCase() + ".")
                    .type(type).build());

            return ResponseEntity.ok(Map.of("message", "Status updated", "status", app.getStatus()));
        }).orElse(ResponseEntity.notFound().build());
    }
}
