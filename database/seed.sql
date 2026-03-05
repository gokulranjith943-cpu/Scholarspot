-- ============================================
-- ScholarSpot Seed Data
-- ============================================

USE scholarspot;

-- Admin user (password: admin123)
INSERT INTO users (name, email, password, role) VALUES
('Admin', 'admin@scholarspot.ai', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN');

-- Demo student (password: student123)
INSERT INTO users (name, email, password, role) VALUES
('John Doe', 'john@university.edu', '$2a$10$hashedpasswordhere123456789012345678901234567890', 'STUDENT'),
('Priya Sharma', 'priya@mail.com', '$2a$10$hashedpasswordhere123456789012345678901234567890', 'STUDENT'),
('Rahul Patel', 'rahul@mail.com', '$2a$10$hashedpasswordhere123456789012345678901234567890', 'STUDENT'),
('Fatima Khan', 'fatima@mail.com', '$2a$10$hashedpasswordhere123456789012345678901234567890', 'STUDENT'),
('Amit Kumar', 'amit@mail.com', '$2a$10$hashedpasswordhere123456789012345678901234567890', 'STUDENT');

-- Student profiles
INSERT INTO students (user_id, course, gpa, category, income, location, profile_complete) VALUES
(2, 'B.Tech', 8.5, 'General', 300000, 'Maharashtra', 70),
(3, 'B.Tech', 9.2, 'OBC', 200000, 'Gujarat', 100),
(4, 'M.Tech', 7.8, 'General', 450000, 'Delhi', 85),
(5, 'B.E.', 8.0, 'Minority', 150000, 'Karnataka', 90),
(6, 'B.Tech', 6.5, 'General', 500000, 'Uttar Pradesh', 60);

-- Scholarships
INSERT INTO scholarships (name, provider, description, category, deadline, amount, min_gpa, max_income, active) VALUES
('AICTE Pragati Scholarship for Girls', 'AICTE', 'For female students in AICTE approved technical institutions', 'Women', DATE_ADD(CURDATE(), INTERVAL 30 DAY), 50000, 7.0, 800000, TRUE),
('National Merit Scholarship', 'MHRD', 'National-level scholarship for meritorious students', 'Merit', DATE_ADD(CURDATE(), INTERVAL 45 DAY), 100000, 8.5, 500000, TRUE),
('Post-Matric Minority Scholarship', 'Ministry of Minority Affairs', 'Financial assistance for minority students', 'Minority', DATE_ADD(CURDATE(), INTERVAL 60 DAY), 25000, 5.0, 200000, TRUE),
('Central Sector Scheme', 'MHRD', 'Government scheme for college and university students', 'Merit', DATE_ADD(CURDATE(), INTERVAL 75 DAY), 20000, 8.0, 450000, TRUE),
('State Technical Education Scholarship', 'DTE Maharashtra', 'State-level technical education support', 'Need', DATE_ADD(CURDATE(), INTERVAL 90 DAY), 35000, 6.5, 600000, TRUE),
('Sitaram Jindal Foundation', 'Jindal Foundation', 'Need-based scholarship for economically weaker students', 'Need', DATE_ADD(CURDATE(), INTERVAL 105 DAY), 15000, 6.0, 250000, TRUE),
('INSPIRE Fellowship', 'DST', 'Innovation in Science Pursuit for Inspired Research', 'Research', DATE_ADD(CURDATE(), INTERVAL 50 DAY), 80000, 9.0, 0, TRUE),
('SC/ST Post-Matric Scholarship', 'Social Justice Ministry', 'For Scheduled Caste and Scheduled Tribe students', 'Minority', DATE_ADD(CURDATE(), INTERVAL 120 DAY), 40000, 5.0, 250000, TRUE),
('Tata Scholarship for Engineers', 'Tata Trust', 'Engineering excellence award for B.Tech students', 'Merit', DATE_ADD(CURDATE(), INTERVAL 65 DAY), 75000, 8.0, 600000, TRUE),
('LIC Golden Jubilee Scholarship', 'LIC', 'Financial support for economically disadvantaged students', 'Need', DATE_ADD(CURDATE(), INTERVAL 80 DAY), 20000, 6.0, 200000, TRUE);

-- Sample notifications for demo student
INSERT INTO notifications (user_id, title, message, type, is_read) VALUES
(2, 'Welcome to ScholarSpot!', 'Your account has been created. Complete your profile for AI-powered recommendations.', 'SYSTEM', FALSE),
(2, 'New Scholarship Match', 'AI found 3 new scholarships matching your profile with >75% compatibility.', 'MATCH', FALSE),
(2, 'Deadline Reminder', 'AICTE Pragati Scholarship deadline is approaching. Apply before it closes!', 'DEADLINE', FALSE);
