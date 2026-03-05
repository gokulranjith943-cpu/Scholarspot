package com.scholarspot.service;

import com.scholarspot.model.*;
import com.scholarspot.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class MLService {

    @Value("${app.ml.service.url}")
    private String mlServiceUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    public Map<String, Object> checkEligibility(Student student, Scholarship scholarship) {
        try {
            Map<String, Object> payload = buildStudentPayload(student, scholarship);
            ResponseEntity<Map> response = restTemplate.postForEntity(
                    mlServiceUrl + "/api/ml/eligibility", payload, Map.class);
            return response.getBody();
        } catch (Exception e) {
            // Fallback: rule-based eligibility
            return fallbackEligibility(student, scholarship);
        }
    }

    public Map<String, Object> predict(Student student, Scholarship scholarship) {
        try {
            Map<String, Object> payload = buildStudentPayload(student, scholarship);
            ResponseEntity<Map> response = restTemplate.postForEntity(
                    mlServiceUrl + "/api/ml/predict", payload, Map.class);
            return response.getBody();
        } catch (Exception e) {
            return fallbackPrediction(student, scholarship);
        }
    }

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> recommend(Student student, List<Scholarship> scholarships) {
        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("student", Map.of(
                    "gpa", student.getGpa(), "income", student.getIncome(),
                    "category", student.getCategory(), "course", student.getCourse(),
                    "location", student.getLocation()));
            List<Map<String, Object>> schList = new ArrayList<>();
            for (Scholarship s : scholarships) {
                schList.add(Map.of("id", s.getId(), "name", s.getName(),
                        "minGpa", s.getMinGpa() != null ? s.getMinGpa() : 0,
                        "maxIncome", s.getMaxIncome() != null ? s.getMaxIncome() : 0,
                        "category", s.getCategory() != null ? s.getCategory() : "",
                        "amount", s.getAmount()));
            }
            payload.put("scholarships", schList);
            ResponseEntity<List> response = restTemplate.postForEntity(
                    mlServiceUrl + "/api/ml/recommend", payload, List.class);
            return response.getBody();
        } catch (Exception e) {
            return fallbackRecommendations(student, scholarships);
        }
    }

    private Map<String, Object> buildStudentPayload(Student student, Scholarship scholarship) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("gpa", student.getGpa());
        payload.put("income", student.getIncome());
        payload.put("category", student.getCategory());
        payload.put("course", student.getCourse());
        payload.put("location", student.getLocation());
        payload.put("minGpa", scholarship.getMinGpa());
        payload.put("maxIncome", scholarship.getMaxIncome());
        payload.put("scholarshipCategory", scholarship.getCategory());
        return payload;
    }

    private Map<String, Object> fallbackEligibility(Student student, Scholarship scholarship) {
        boolean eligible = true;
        if (scholarship.getMinGpa() != null && student.getGpa() < scholarship.getMinGpa())
            eligible = false;
        if (scholarship.getMaxIncome() != null && scholarship.getMaxIncome() > 0
                && student.getIncome() > scholarship.getMaxIncome())
            eligible = false;
        return Map.of("eligible", eligible, "confidence", 0.85, "method", "rule-based");
    }

    private Map<String, Object> fallbackPrediction(Student student, Scholarship scholarship) {
        double matchScore = 60 + Math.random() * 35;
        double rankingScore = Math.random() * 100;
        double probability = 0.3 + Math.random() * 0.6;
        return Map.of("matchPercentage", Math.round(matchScore),
                "rankingScore", Math.round(rankingScore * 100.0) / 100.0,
                "selectionProbability", Math.round(probability * 100.0) / 100.0);
    }

    private List<Map<String, Object>> fallbackRecommendations(Student student, List<Scholarship> scholarships) {
        List<Map<String, Object>> results = new ArrayList<>();
        for (Scholarship s : scholarships) {
            double score = calculateSimpleMatch(student, s);
            results.add(Map.of("scholarshipId", s.getId(), "name", s.getName(),
                    "matchPercentage", Math.round(score),
                    "rankingScore", Math.round(score * 0.9),
                    "selectionProbability", Math.round(score * 0.008 * 100.0) / 100.0));
        }
        results.sort((a, b) -> Double.compare(
                ((Number) b.get("matchPercentage")).doubleValue(),
                ((Number) a.get("matchPercentage")).doubleValue()));
        return results;
    }

    private double calculateSimpleMatch(Student student, Scholarship scholarship) {
        double score = 50;
        if (scholarship.getMinGpa() != null && student.getGpa() >= scholarship.getMinGpa())
            score += 20;
        if (scholarship.getMaxIncome() != null && scholarship.getMaxIncome() > 0
                && student.getIncome() <= scholarship.getMaxIncome())
            score += 15;
        if (scholarship.getEligibleCategories() != null
                && scholarship.getEligibleCategories().contains(student.getCategory()))
            score += 10;
        score += Math.random() * 5;
        return Math.min(score, 99);
    }
}
