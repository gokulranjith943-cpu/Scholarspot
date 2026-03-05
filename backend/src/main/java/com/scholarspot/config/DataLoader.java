package com.scholarspot.config;

import com.scholarspot.model.*;
import com.scholarspot.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
public class DataLoader implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private ScholarshipRepository scholarshipRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private NotificationRepository notificationRepository;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0)
            return;

        // Admin user
        User admin = userRepository.save(User.builder()
                .name("Admin").email("admin@scholarspot.ai")
                .password(passwordEncoder.encode("admin123"))
                .role(User.Role.ADMIN).build());

        // Demo student
        User studentUser = userRepository.save(User.builder()
                .name("John Doe").email("john@university.edu")
                .password(passwordEncoder.encode("student123"))
                .role(User.Role.STUDENT).build());

        Student student = studentRepository.save(Student.builder()
                .user(studentUser).course("B.Tech").gpa(8.5)
                .category("General").income(300000)
                .location("Maharashtra").profileComplete(70).build());

        // Sample scholarships
        String[][] data = {
                { "AICTE Pragati Scholarship for Girls", "AICTE", "For female students in AICTE approved institutions",
                        "Women", "50000", "7.0", "800000" },
                { "National Merit Scholarship", "MHRD", "National-level merit scholarship", "Merit", "100000", "8.5",
                        "500000" },
                { "Post-Matric Minority Scholarship", "Ministry of Minority Affairs", "For minority community students",
                        "Minority", "25000", "5.0", "200000" },
                { "Central Sector Scheme", "MHRD", "Central government scheme for college students", "Merit", "20000",
                        "8.0", "450000" },
                { "State Technical Education Scholarship", "DTE Maharashtra", "State technical education support",
                        "Need", "35000", "6.5", "600000" },
                { "Sitaram Jindal Foundation", "Jindal Foundation", "Need-based scholarship", "Need", "15000", "6.0",
                        "250000" },
                { "INSPIRE Fellowship", "DST", "Innovation in Science Pursuit for Research", "Research", "80000", "9.0",
                        "0" },
                { "SC/ST Post-Matric Scholarship", "Social Justice Ministry", "For SC/ST students", "Minority", "40000",
                        "5.0", "250000" },
                { "Tata Scholarship for Engineers", "Tata Trust", "Engineering excellence award", "Merit", "75000",
                        "8.0", "600000" },
                { "LIC Golden Jubilee Scholarship", "LIC", "Financial support for students", "Need", "20000", "6.0",
                        "200000" },
                { "Pragati Scholarship for Girls", "AICTE", "Technical education for girls", "Women", "50000", "7.0",
                        "800000" },
                { "Kishore Vaigyanik Protsahan Yojana", "IISc", "Science aptitude scholarship", "Research", "60000",
                        "8.5", "0" },
                { "Begum Hazrat Mahal Scholarship", "Maulana Azad Foundation", "For minority girls", "Minority",
                        "12000", "5.0", "200000" },
                { "AICTE Saksham Scholarship", "AICTE", "For differently-abled students", "Need", "50000", "6.0",
                        "800000" },
                { "Prime Minister Scholarship Scheme", "WARB", "For wards of armed forces", "Merit", "36000", "6.0",
                        "0" },
        };

        for (int i = 0; i < data.length; i++) {
            scholarshipRepository.save(Scholarship.builder()
                    .name(data[i][0]).provider(data[i][1]).description(data[i][2])
                    .category(data[i][3]).amount(new BigDecimal(data[i][4]))
                    .minGpa(Double.parseDouble(data[i][5]))
                    .maxIncome(Integer.parseInt(data[i][6]))
                    .deadline(LocalDate.now().plusDays(30 + i * 15))
                    .active(true).build());
        }

        // Welcome notification
        notificationRepository.save(Notification.builder()
                .user(studentUser).title("Welcome to ScholarSpot!")
                .message("Your account is ready. Complete your profile for AI-powered scholarship recommendations.")
                .type("SYSTEM").build());
    }
}
