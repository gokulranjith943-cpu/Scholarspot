package com.scholarspot.controller;

import com.scholarspot.dto.AuthDTO;
import com.scholarspot.model.*;
import com.scholarspot.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private UserRepository userRepository;

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(@AuthenticationPrincipal User user) {
        return studentRepository.findByUser(user)
                .map(s -> ResponseEntity.ok(Map.of(
                        "id", s.getId(), "name", user.getName(), "email", user.getEmail(),
                        "course", s.getCourse(), "gpa", s.getGpa(),
                        "category", s.getCategory(), "income", s.getIncome(),
                        "location", s.getLocation(), "profileComplete", s.getProfileComplete())))
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(@AuthenticationPrincipal User user,
            @RequestBody AuthDTO.ProfileUpdateRequest req) {
        Student student = studentRepository.findByUser(user).orElseThrow();
        if (req.getName() != null) {
            user.setName(req.getName());
            userRepository.save(user);
        }
        if (req.getCourse() != null)
            student.setCourse(req.getCourse());
        if (req.getGpa() != null)
            student.setGpa(req.getGpa());
        if (req.getCategory() != null)
            student.setCategory(req.getCategory());
        if (req.getIncome() != null)
            student.setIncome(req.getIncome());
        if (req.getLocation() != null)
            student.setLocation(req.getLocation());
        student.setProfileComplete(calculateCompletion(student));

        if (req.getCurrentPassword() != null && req.getNewPassword() != null) {
            if (!passwordEncoder.matches(req.getCurrentPassword(), user.getPassword())) {
                return ResponseEntity.badRequest().body(Map.of("message", "Current password incorrect"));
            }
            user.setPassword(passwordEncoder.encode(req.getNewPassword()));
            userRepository.save(user);
        }

        studentRepository.save(student);
        return ResponseEntity.ok(Map.of("message", "Profile updated", "profileComplete", student.getProfileComplete()));
    }

    private int calculateCompletion(Student s) {
        int score = 30; // base
        if (s.getCourse() != null)
            score += 15;
        if (s.getGpa() != null)
            score += 15;
        if (s.getCategory() != null)
            score += 10;
        if (s.getIncome() != null)
            score += 15;
        if (s.getLocation() != null)
            score += 15;
        return Math.min(score, 100);
    }
}
