package com.scholarspot.controller;

import com.scholarspot.model.*;
import com.scholarspot.repository.*;
import com.scholarspot.service.MLService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/eligibility")
public class EligibilityController {

    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private ScholarshipRepository scholarshipRepository;
    @Autowired
    private MLService mlService;

    @PostMapping("/check")
    public ResponseEntity<?> checkEligibility(@AuthenticationPrincipal User user,
            @RequestBody Map<String, Long> req) {
        Student student = studentRepository.findByUser(user).orElseThrow();
        Scholarship scholarship = scholarshipRepository.findById(req.get("scholarshipId")).orElseThrow();
        Map<String, Object> result = mlService.checkEligibility(student, scholarship);
        return ResponseEntity.ok(result);
    }
}
