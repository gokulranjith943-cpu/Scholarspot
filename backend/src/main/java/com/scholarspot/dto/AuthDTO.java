package com.scholarspot.dto;

public class AuthDTO {

    public static class RegisterRequest {
        private String name, email, password, course, category, location;
        private Double gpa;
        private Integer income;

        public RegisterRequest() {}
        public RegisterRequest(String name, String email, String password, String course, Double gpa, String category, Integer income, String location) {
            this.name = name; this.email = email; this.password = password; this.course = course;
            this.gpa = gpa; this.category = category; this.income = income; this.location = location;
        }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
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
    }

    public static class LoginRequest {
        private String email, password;
        public LoginRequest() {}
        public LoginRequest(String email, String password) { this.email = email; this.password = password; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    public static class AuthResponse {
        private String token;
        private UserInfo user;

        public AuthResponse() {}
        public AuthResponse(String token, UserInfo user) { this.token = token; this.user = user; }
        public String getToken() { return token; }
        public void setToken(String token) { this.token = token; }
        public UserInfo getUser() { return user; }
        public void setUser(UserInfo user) { this.user = user; }

        public static AuthResponseBuilder builder() { return new AuthResponseBuilder(); }
        public static class AuthResponseBuilder {
            private String token;
            private UserInfo user;
            public AuthResponseBuilder token(String t) { this.token = t; return this; }
            public AuthResponseBuilder user(UserInfo u) { this.user = u; return this; }
            public AuthResponse build() { return new AuthResponse(token, user); }
        }
    }

    public static class UserInfo {
        private Long id;
        private String name, email, role;

        public UserInfo() {}
        public UserInfo(Long id, String name, String email, String role) {
            this.id = id; this.name = name; this.email = email; this.role = role;
        }
        public Long getId() { return id; }
        public String getName() { return name; }
        public String getEmail() { return email; }
        public String getRole() { return role; }

        public static UserInfoBuilder builder() { return new UserInfoBuilder(); }
        public static class UserInfoBuilder {
            private Long id;
            private String name, email, role;
            public UserInfoBuilder id(Long i) { this.id = i; return this; }
            public UserInfoBuilder name(String n) { this.name = n; return this; }
            public UserInfoBuilder email(String e) { this.email = e; return this; }
            public UserInfoBuilder role(String r) { this.role = r; return this; }
            public UserInfo build() { return new UserInfo(id, name, email, role); }
        }
    }

    public static class ProfileUpdateRequest {
        private String name, course, category, location, currentPassword, newPassword;
        private Double gpa;
        private Integer income;

        public ProfileUpdateRequest() {}
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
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
        public String getCurrentPassword() { return currentPassword; }
        public void setCurrentPassword(String currentPassword) { this.currentPassword = currentPassword; }
        public String getNewPassword() { return newPassword; }
        public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
    }

    public static class ChatRequest {
        private String message;
        public ChatRequest() {}
        public ChatRequest(String message) { this.message = message; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
    }

    public static class ChatResponse {
        private String reply;
        public ChatResponse() {}
        public ChatResponse(String reply) { this.reply = reply; }
        public String getReply() { return reply; }
        public void setReply(String reply) { this.reply = reply; }
    }

    public static class ApplicationRequest {
        private Long scholarshipId;
        public ApplicationRequest() {}
        public ApplicationRequest(Long scholarshipId) { this.scholarshipId = scholarshipId; }
        public Long getScholarshipId() { return scholarshipId; }
        public void setScholarshipId(Long scholarshipId) { this.scholarshipId = scholarshipId; }
    }

    public static class ErrorResponse {
        private String message;
        private int status;

        public ErrorResponse() {}
        public ErrorResponse(String message, int status) { this.message = message; this.status = status; }
        public String getMessage() { return message; }
        public int getStatus() { return status; }

        public static ErrorResponseBuilder builder() { return new ErrorResponseBuilder(); }
        public static class ErrorResponseBuilder {
            private String message;
            private int status;
            public ErrorResponseBuilder message(String m) { this.message = m; return this; }
            public ErrorResponseBuilder status(int s) { this.status = s; return this; }
            public ErrorResponse build() { return new ErrorResponse(message, status); }
        }
    }
}
