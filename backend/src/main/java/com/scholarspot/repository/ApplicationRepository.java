package com.scholarspot.repository;

import com.scholarspot.model.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    List<Application> findByStudentId(Long studentId);

    List<Application> findByScholarshipId(Long scholarshipId);

    long countByStatus(Application.Status status);
}
