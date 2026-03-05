package com.scholarspot.model;

import jakarta.persistence.*;

@Entity
@Table(name = "students")
public class Student {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    private String course;
    private Double gpa;
    private String category;
    private Integer income;
    private String location;

    @Column(name = "academic_data", columnDefinition = "TEXT")
    private String academicData;

    @Column(name = "profile_complete")
    private Integer profileComplete = 70;

    public Student() {}

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }
    public Double getGpa() { return gpa; }
    public void setGpa(Double gpa) { this.gpa = gpa; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public Integer getIncome() { return income; }
    public void setIncome(Integer income) { this.income = income; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getAcademicData() { return academicData; }
    public void setAcademicData(String academicData) { this.academicData = academicData; }
    public Integer getProfileComplete() { return profileComplete; }
    public void setProfileComplete(Integer profileComplete) { this.profileComplete = profileComplete; }

    // Builder
    public static StudentBuilder builder() { return new StudentBuilder(); }

    public static class StudentBuilder {
        private User user;
        private String course;
        private Double gpa;
        private String category;
        private Integer income;
        private String location;
        private Integer profileComplete = 70;

        public StudentBuilder user(User user) { this.user = user; return this; }
        public StudentBuilder course(String course) { this.course = course; return this; }
        public StudentBuilder gpa(Double gpa) { this.gpa = gpa; return this; }
        public StudentBuilder category(String category) { this.category = category; return this; }
        public StudentBuilder income(Integer income) { this.income = income; return this; }
        public StudentBuilder location(String location) { this.location = location; return this; }
        public StudentBuilder profileComplete(Integer profileComplete) { this.profileComplete = profileComplete; return this; }

        public Student build() {
            Student s = new Student();
            s.user = this.user; s.course = this.course; s.gpa = this.gpa;
            s.category = this.category; s.income = this.income; s.location = this.location;
            s.profileComplete = this.profileComplete;
            return s;
        }
    }
}
