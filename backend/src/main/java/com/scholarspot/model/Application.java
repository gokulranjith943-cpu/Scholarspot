package com.scholarspot.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "applications")
public class Application {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne @JoinColumn(name = "scholarship_id", nullable = false)
    private Scholarship scholarship;

    @Enumerated(EnumType.STRING)
    private Status status = Status.SUBMITTED;

    @Column(name = "match_score")
    private Double matchScore;

    @Column(name = "ranking_score")
    private Double rankingScore;

    @Column(name = "selection_probability")
    private Double selectionProbability;

    @Column(name = "applied_at")
    private LocalDateTime appliedAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    public enum Status { SUBMITTED, UNDER_REVIEW, APPROVED, REJECTED }

    public Application() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }
    public Scholarship getScholarship() { return scholarship; }
    public void setScholarship(Scholarship scholarship) { this.scholarship = scholarship; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public Double getMatchScore() { return matchScore; }
    public void setMatchScore(Double matchScore) { this.matchScore = matchScore; }
    public Double getRankingScore() { return rankingScore; }
    public void setRankingScore(Double rankingScore) { this.rankingScore = rankingScore; }
    public Double getSelectionProbability() { return selectionProbability; }
    public void setSelectionProbability(Double selectionProbability) { this.selectionProbability = selectionProbability; }
    public LocalDateTime getAppliedAt() { return appliedAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public static ApplicationBuilder builder() { return new ApplicationBuilder(); }

    public static class ApplicationBuilder {
        private Student student;
        private Scholarship scholarship;
        private Status status = Status.SUBMITTED;
        private Double matchScore, rankingScore, selectionProbability;

        public ApplicationBuilder student(Student s) { this.student = s; return this; }
        public ApplicationBuilder scholarship(Scholarship s) { this.scholarship = s; return this; }
        public ApplicationBuilder status(Status s) { this.status = s; return this; }
        public ApplicationBuilder matchScore(Double m) { this.matchScore = m; return this; }
        public ApplicationBuilder rankingScore(Double r) { this.rankingScore = r; return this; }
        public ApplicationBuilder selectionProbability(Double p) { this.selectionProbability = p; return this; }

        public Application build() {
            Application a = new Application();
            a.student = this.student; a.scholarship = this.scholarship; a.status = this.status;
            a.matchScore = this.matchScore; a.rankingScore = this.rankingScore;
            a.selectionProbability = this.selectionProbability;
            return a;
        }
    }
}
