package com.scholarspot.controller;

import com.scholarspot.model.*;
import com.scholarspot.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/analytics")
@PreAuthorize("hasRole('ADMIN')")
public class AnalyticsController {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private ScholarshipRepository scholarshipRepository;
    @Autowired
    private ApplicationRepository applicationRepository;
    @Autowired
    private DocumentRepository documentRepository;

    @GetMapping("/overview")
    public ResponseEntity<?> getOverview() {
        Map<String, Object> data = new HashMap<>();
        data.put("totalStudents", userRepository.countByRole(User.Role.STUDENT));
        data.put("totalScholarships", scholarshipRepository.countByActiveTrue());
        data.put("totalApplications", applicationRepository.count());
        data.put("approvedApplications", applicationRepository.countByStatus(Application.Status.APPROVED));
        data.put("pendingApplications", applicationRepository.countByStatus(Application.Status.SUBMITTED));
        data.put("rejectedApplications", applicationRepository.countByStatus(Application.Status.REJECTED));
        data.put("verifiedDocuments", documentRepository.countByStatus(Document.Status.VERIFIED));
        data.put("flaggedDocuments", documentRepository.findByFlaggedTrue().size());

        long total = applicationRepository.count();
        long approved = applicationRepository.countByStatus(Application.Status.APPROVED);
        data.put("successRate", total > 0 ? Math.round((double) approved / total * 100) : 0);

        return ResponseEntity.ok(data);
    }

    @GetMapping("/category-stats")
    public ResponseEntity<?> getCategoryStats() {
        List<Map<String, Object>> stats = new ArrayList<>();
        for (String cat : Arrays.asList("General", "OBC", "SC", "ST", "EWS", "Minority")) {
            stats.add(Map.of("category", cat, "count", studentRepository.countByCategory(cat)));
        }
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/applications")
    public ResponseEntity<?> getAllApplications() {
        return ResponseEntity.ok(applicationRepository.findAll());
    }
}
