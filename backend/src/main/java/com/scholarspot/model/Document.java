package com.scholarspot.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "documents")
public class Document {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(name = "file_name")
    private String fileName;

    @Column(name = "file_path")
    private String filePath;

    @Column(name = "doc_type")
    private String docType;

    @Enumerated(EnumType.STRING)
    private Status status = Status.PENDING;

    @Column(name = "ocr_text", columnDefinition = "TEXT")
    private String ocrText;

    @Column(name = "ocr_confidence")
    private Double ocrConfidence;

    @Column(name = "flagged")
    private Boolean flagged = false;

    @Column(name = "flag_reason")
    private String flagReason;

    @Column(name = "uploaded_at")
    private LocalDateTime uploadedAt = LocalDateTime.now();

    public enum Status { PENDING, VERIFIED, REJECTED, FLAGGED }

    public Document() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
    public String getDocType() { return docType; }
    public void setDocType(String docType) { this.docType = docType; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public String getOcrText() { return ocrText; }
    public void setOcrText(String ocrText) { this.ocrText = ocrText; }
    public Double getOcrConfidence() { return ocrConfidence; }
    public void setOcrConfidence(Double ocrConfidence) { this.ocrConfidence = ocrConfidence; }
    public Boolean getFlagged() { return flagged; }
    public void setFlagged(Boolean flagged) { this.flagged = flagged; }
    public String getFlagReason() { return flagReason; }
    public void setFlagReason(String flagReason) { this.flagReason = flagReason; }
    public LocalDateTime getUploadedAt() { return uploadedAt; }
    public void setUploadedAt(LocalDateTime uploadedAt) { this.uploadedAt = uploadedAt; }

    public static DocumentBuilder builder() { return new DocumentBuilder(); }

    public static class DocumentBuilder {
        private Student student;
        private String fileName, filePath, docType;
        private Status status = Status.PENDING;

        public DocumentBuilder student(Student s) { this.student = s; return this; }
        public DocumentBuilder fileName(String f) { this.fileName = f; return this; }
        public DocumentBuilder filePath(String f) { this.filePath = f; return this; }
        public DocumentBuilder docType(String d) { this.docType = d; return this; }
        public DocumentBuilder status(Status s) { this.status = s; return this; }

        public Document build() {
            Document d = new Document();
            d.student = this.student; d.fileName = this.fileName; d.filePath = this.filePath;
            d.docType = this.docType; d.status = this.status;
            return d;
        }
    }
}
