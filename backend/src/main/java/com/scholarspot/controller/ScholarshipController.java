package com.scholarspot.controller;

import com.scholarspot.model.*;
import com.scholarspot.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/scholarships")
public class ScholarshipController {

    @Autowired
    private ScholarshipRepository scholarshipRepository;

    @GetMapping
    public ResponseEntity<List<Scholarship>> getAll() {
        return ResponseEntity.ok(scholarshipRepository.findByActiveTrue());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Scholarship> getById(@PathVariable Long id) {
        return scholarshipRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Scholarship> create(@RequestBody Scholarship scholarship) {
        return ResponseEntity.ok(scholarshipRepository.save(scholarship));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Scholarship> update(@PathVariable Long id, @RequestBody Scholarship req) {
        return scholarshipRepository.findById(id).map(s -> {
            if (req.getName() != null)
                s.setName(req.getName());
            if (req.getProvider() != null)
                s.setProvider(req.getProvider());
            if (req.getDescription() != null)
                s.setDescription(req.getDescription());
            if (req.getAmount() != null)
                s.setAmount(req.getAmount());
            if (req.getDeadline() != null)
                s.setDeadline(req.getDeadline());
            if (req.getMinGpa() != null)
                s.setMinGpa(req.getMinGpa());
            if (req.getMaxIncome() != null)
                s.setMaxIncome(req.getMaxIncome());
            return ResponseEntity.ok(scholarshipRepository.save(s));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        scholarshipRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
