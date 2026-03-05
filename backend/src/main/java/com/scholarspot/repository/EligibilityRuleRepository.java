package com.scholarspot.repository;

import com.scholarspot.model.EligibilityRule;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EligibilityRuleRepository extends JpaRepository<EligibilityRule, Long> {
    List<EligibilityRule> findByScholarshipId(Long scholarshipId);
}
