package com.scholarspot.repository;

import com.scholarspot.model.Scholarship;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ScholarshipRepository extends JpaRepository<Scholarship, Long> {
    List<Scholarship> findByActiveTrue();

    List<Scholarship> findByCategory(String category);

    long countByActiveTrue();
}
