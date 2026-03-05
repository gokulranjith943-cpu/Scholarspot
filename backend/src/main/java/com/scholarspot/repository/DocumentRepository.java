package com.scholarspot.repository;

import com.scholarspot.model.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DocumentRepository extends JpaRepository<Document, Long> {
    List<Document> findByStudentId(Long studentId);

    List<Document> findByFlaggedTrue();

    long countByStatus(Document.Status status);
}
