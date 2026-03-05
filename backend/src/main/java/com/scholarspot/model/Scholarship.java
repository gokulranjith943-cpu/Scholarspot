package com.scholarspot.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "scholarships")
public class Scholarship {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;
    private String provider;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String criteria;

    private String category;
    private LocalDate deadline;
    private BigDecimal amount;

    @Column(name = "min_gpa")
    private Double minGpa;

    @Column(name = "max_income")
    private Integer maxIncome;

    @Column(name = "eligible_courses")
    private String eligibleCourses;

    @Column(name = "eligible_categories")
    private String eligibleCategories;

    @Column(name = "eligible_locations")
    private String eligibleLocations;

    private Boolean active = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    public Scholarship() {}

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getProvider() { return provider; }
    public void setProvider(String provider) { this.provider = provider; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCriteria() { return criteria; }
    public void setCriteria(String criteria) { this.criteria = criteria; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public Double getMinGpa() { return minGpa; }
    public void setMinGpa(Double minGpa) { this.minGpa = minGpa; }
    public Integer getMaxIncome() { return maxIncome; }
    public void setMaxIncome(Integer maxIncome) { this.maxIncome = maxIncome; }
    public String getEligibleCourses() { return eligibleCourses; }
    public void setEligibleCourses(String eligibleCourses) { this.eligibleCourses = eligibleCourses; }
    public String getEligibleCategories() { return eligibleCategories; }
    public void setEligibleCategories(String eligibleCategories) { this.eligibleCategories = eligibleCategories; }
    public String getEligibleLocations() { return eligibleLocations; }
    public void setEligibleLocations(String eligibleLocations) { this.eligibleLocations = eligibleLocations; }
    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    // Builder
    public static ScholarshipBuilder builder() { return new ScholarshipBuilder(); }

    public static class ScholarshipBuilder {
        private String name, provider, description, category, eligibleCourses, eligibleCategories;
        private LocalDate deadline;
        private BigDecimal amount;
        private Double minGpa;
        private Integer maxIncome;
        private Boolean active = true;

        public ScholarshipBuilder name(String name) { this.name = name; return this; }
        public ScholarshipBuilder provider(String provider) { this.provider = provider; return this; }
        public ScholarshipBuilder description(String description) { this.description = description; return this; }
        public ScholarshipBuilder category(String category) { this.category = category; return this; }
        public ScholarshipBuilder deadline(LocalDate deadline) { this.deadline = deadline; return this; }
        public ScholarshipBuilder amount(BigDecimal amount) { this.amount = amount; return this; }
        public ScholarshipBuilder minGpa(Double minGpa) { this.minGpa = minGpa; return this; }
        public ScholarshipBuilder maxIncome(Integer maxIncome) { this.maxIncome = maxIncome; return this; }
        public ScholarshipBuilder eligibleCourses(String c) { this.eligibleCourses = c; return this; }
        public ScholarshipBuilder eligibleCategories(String c) { this.eligibleCategories = c; return this; }
        public ScholarshipBuilder active(Boolean active) { this.active = active; return this; }

        public Scholarship build() {
            Scholarship s = new Scholarship();
            s.name = this.name; s.provider = this.provider; s.description = this.description;
            s.category = this.category; s.deadline = this.deadline; s.amount = this.amount;
            s.minGpa = this.minGpa; s.maxIncome = this.maxIncome; s.active = this.active;
            s.eligibleCourses = this.eligibleCourses; s.eligibleCategories = this.eligibleCategories;
            return s;
        }
    }
}
