package com.scholarspot.controller;

import com.scholarspot.dto.AuthDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chatbot")
public class ChatbotController {

    @PostMapping("/ask")
    public ResponseEntity<AuthDTO.ChatResponse> ask(@RequestBody AuthDTO.ChatRequest request) {
        String reply = generateReply(request.getMessage());
        return ResponseEntity.ok(new AuthDTO.ChatResponse(reply));
    }

    private String generateReply(String message) {
        if (message == null)
            return "I didn't understand that. Could you rephrase?";
        String lower = message.toLowerCase();

        if (lower.contains("eligib"))
            return "Eligibility is checked using our Decision Tree AI model. It considers your GPA, income, category, course, and location against each scholarship's criteria. Go to Scholarships and click 'Check Eligibility' for an instant AI assessment.";
        if (lower.contains("apply") || lower.contains("application"))
            return "To apply: 1) Complete your profile with academic details 2) Upload required documents for OCR verification 3) Browse AI-matched scholarships 4) Click 'Apply Now'. Our system auto-verifies eligibility before submission.";
        if (lower.contains("document") || lower.contains("upload") || lower.contains("ocr"))
            return "Upload your documents (marksheets, income/caste certificates) on the Documents page. Our Tesseract OCR engine extracts text, validates content, checks for tampering, and flags suspicious files. Supported: PDF, JPG, PNG (max 10MB).";
        if (lower.contains("deadline"))
            return "Deadline alerts are sent via dashboard notifications and email. Currently, 3 scholarships are closing within 30 days. Check the Scholarships page for specific dates.";
        if (lower.contains("recommend") || lower.contains("match"))
            return "Our Random Forest model calculates match percentage, ranking score, and selection probability. Collaborative Filtering learns from similar student profiles. Higher match % = better fit for your profile.";
        if (lower.contains("hello") || lower.contains("hi"))
            return "Hello! 👋 I'm ScholarBot. I help with eligibility questions, application guidance, document requirements, and scholarship recommendations. What would you like to know?";
        if (lower.contains("thank"))
            return "You're welcome! 😊 Good luck with your scholarship applications!";

        return "I can help with: scholarship eligibility, application process, document uploads & OCR, deadlines, and AI recommendations. Try asking about any of these!";
    }
}
