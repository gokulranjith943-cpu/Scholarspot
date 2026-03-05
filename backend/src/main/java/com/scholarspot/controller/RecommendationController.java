package com.scholarspot.controller;

import com.scholarspot.model.*;
import com.scholarspot.repository.*;
import com.scholarspot.service.MLService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {

    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private ScholarshipRepository scholarshipRepository;
    @Autowired
    private MLService mlService;

    @GetMapping
    public ResponseEntity<?> getRecommendations(@AuthenticationPrincipal User user) {
        Student student = studentRepository.findByUser(user).orElseThrow();
        List<Scholarship> scholarships = scholarshipRepository.findByActiveTrue();
        List<Map<String, Object>> recommendations = mlService.recommend(student, scholarships);
        return ResponseEntity.ok(recommendations);
    }

    @GetMapping("/{studentId}")
    public ResponseEntity<?> getRecommendationsForStudent(@PathVariable Long studentId) {
        Student student = studentRepository.findById(studentId).orElseThrow();
        List<Scholarship> scholarships = scholarshipRepository.findByActiveTrue();
        List<Map<String, Object>> recommendations = mlService.recommend(student, scholarships);
        return ResponseEntity.ok(recommendations);
    }
}
