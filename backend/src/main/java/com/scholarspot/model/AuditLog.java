package com.scholarspot.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs")
public class AuditLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String action;

    @Column(name = "user_id")
    private Long userId;

    private String details;

    @Column(name = "ip_address")
    private String ipAddress;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    public AuditLog() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public static AuditLogBuilder builder() { return new AuditLogBuilder(); }

    public static class AuditLogBuilder {
        private String action, details, ipAddress;
        private Long userId;

        public AuditLogBuilder action(String a) { this.action = a; return this; }
        public AuditLogBuilder userId(Long u) { this.userId = u; return this; }
        public AuditLogBuilder details(String d) { this.details = d; return this; }
        public AuditLogBuilder ipAddress(String i) { this.ipAddress = i; return this; }

        public AuditLog build() {
            AuditLog a = new AuditLog();
            a.action = this.action; a.userId = this.userId; a.details = this.details; a.ipAddress = this.ipAddress;
            return a;
        }
    }
}
