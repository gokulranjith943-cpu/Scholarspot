package com.scholarspot.repository;

import com.scholarspot.model.Student;
import com.scholarspot.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByUser(User user);

    Optional<Student> findByUserId(Long userId);

    List<Student> findByCategory(String category);

    long countByCategory(String category);
}
