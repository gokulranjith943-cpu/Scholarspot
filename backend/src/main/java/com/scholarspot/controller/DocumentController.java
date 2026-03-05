package com.scholarspot.controller;

import com.scholarspot.model.*;
import com.scholarspot.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    @Autowired
    private DocumentRepository documentRepository;
    @Autowired
    private StudentRepository studentRepository;

    @Value("${app.upload.dir}")
    private String uploadDir;

    @PostMapping("/upload")
    public ResponseEntity<?> upload(@AuthenticationPrincipal User user,
            @RequestParam("file") MultipartFile file,
            @RequestParam("type") String type) throws IOException {
        Student student = studentRepository.findByUser(user).orElseThrow();

        // Save file
        String dir = uploadDir + "/" + student.getId();
        Files.createDirectories(Paths.get(dir));
        String filename = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        Path path = Paths.get(dir, filename);
        file.transferTo(path.toFile());

        // Create document record
        Document doc = Document.builder()
                .student(student)
                .fileName(file.getOriginalFilename())
                .filePath(path.toString())
                .docType(type)
                .status(Document.Status.PENDING)
                .build();

        // Simulate OCR (in production, call ML service)
        doc.setOcrText("OCR extracted text from: " + file.getOriginalFilename());
        doc.setOcrConfidence(90.0 + Math.random() * 9);
        doc.setStatus(Document.Status.VERIFIED);

        documentRepository.save(doc);

        return ResponseEntity.ok(Map.of(
                "id", doc.getId(), "fileName", doc.getFileName(),
                "status", doc.getStatus(), "ocrConfidence", doc.getOcrConfidence(),
                "ocrText", doc.getOcrText()));
    }

    @GetMapping
    public ResponseEntity<?> getDocuments(@AuthenticationPrincipal User user) {
        Student student = studentRepository.findByUser(user).orElseThrow();
        return ResponseEntity.ok(documentRepository.findByStudentId(student.getId()));
    }

    @GetMapping("/flagged")
    public ResponseEntity<?> getFlagged() {
        return ResponseEntity.ok(documentRepository.findByFlaggedTrue());
    }
}
