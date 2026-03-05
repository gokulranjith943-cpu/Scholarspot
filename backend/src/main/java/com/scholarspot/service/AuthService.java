package com.scholarspot.service;

import com.scholarspot.dto.AuthDTO;
import com.scholarspot.model.*;
import com.scholarspot.repository.*;
import com.scholarspot.security.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JwtUtils jwtUtils;
    @Autowired
    private AuditLogRepository auditLogRepository;

    @Transactional
    public AuthDTO.AuthResponse register(AuthDTO.RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        User user = User.builder()
                .name(req.getName())
                .email(req.getEmail())
                .password(passwordEncoder.encode(req.getPassword()))
                .role(User.Role.STUDENT)
                .build();
        user = userRepository.save(user);

        Student student = Student.builder()
                .user(user)
                .course(req.getCourse())
                .gpa(req.getGpa())
                .category(req.getCategory())
                .income(req.getIncome())
                .location(req.getLocation())
                .profileComplete(70)
                .build();
        studentRepository.save(student);

        auditLogRepository.save(AuditLog.builder()
                .action("USER_REGISTER").userId(user.getId())
                .details("New student registered: " + user.getEmail()).build());

        String token = jwtUtils.generateToken(user.getEmail(), user.getRole().name());
        return AuthDTO.AuthResponse.builder()
                .token(token)
                .user(AuthDTO.UserInfo.builder()
                        .id(user.getId()).name(user.getName())
                        .email(user.getEmail()).role(user.getRole().name())
                        .build())
                .build();
    }

    public AuthDTO.AuthResponse login(AuthDTO.LoginRequest req) {
        User user = userRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));

        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }

        auditLogRepository.save(AuditLog.builder()
                .action("USER_LOGIN").userId(user.getId())
                .details("User logged in: " + user.getEmail()).build());

        String token = jwtUtils.generateToken(user.getEmail(), user.getRole().name());
        return AuthDTO.AuthResponse.builder()
                .token(token)
                .user(AuthDTO.UserInfo.builder()
                        .id(user.getId()).name(user.getName())
                        .email(user.getEmail()).role(user.getRole().name())
                        .build())
                .build();
    }
}
