-- ============================================================
-- CAMPUS COMPLAINT & GRIEVANCE REDRESSAL SYSTEM
-- MASTER DEMO & PRODUCTION SEED DATA (MySQL 8.0+)
--
-- Passwords:
--   Students: Student@123  (BCrypt: $2a$10$ZitFOgX1uOyNp2tb01fiJu3euVI3PNJZaq7AfTyu1mPc2jD2J5wmi)
--   Staff:    Staff@123    (BCrypt: $2a$10$qwUrA2YKKEO20P5VmvSf4ej65r4xj./J78nCHe5HW8hElXXNaUM.S)
--   Admin:    Admin@123    (BCrypt: $2a$10$dVc2As4HE26xUUzxIG.aQepjAj9oPUimb2Lfjpp1lWfjT5XOlxDjK)
--   Legacy:   Password@123 (BCrypt: $2a$10$LpxwTLEhn7Wv2OaqHtqWIuqiA1YAiTVWuv7Z7Ndzhqv8HXjrknimG)
-- ============================================================

USE campus_grievance_db;

-- ------------------------------------------------------------
-- 1. Departments
-- ------------------------------------------------------------
INSERT INTO departments (id, name, description, contact_email) VALUES
(1, 'Hostel Department', 'Manages student accommodation, rooms, and facilities', 'hostel.admin@campus.edu'),
(2, 'Mess Department', 'Manages dining hall food quality, hygiene, and catering services', 'mess.admin@campus.edu'),
(3, 'Academic Department', 'Manages courses, exams, faculty issues, and transcripts', 'academic.admin@campus.edu'),
(4, 'Infrastructure Department', 'Manages campus maintenance, electricity, plumbing, and IT Wi-Fi', 'maintenance.admin@campus.edu'),
(5, 'General Administration', 'Handles general student grievances, security, and administrative affairs', 'admin@campus.edu'),
(6, 'Other / General Support', 'Provides campus auxiliary support, security, transport, maintenance, and general student/staff services', 'support.admin@campus.edu')
ON DUPLICATE KEY UPDATE name=VALUES(name), description=VALUES(description), contact_email=VALUES(contact_email);

-- ------------------------------------------------------------
-- 2. Complaint Categories
-- ------------------------------------------------------------
INSERT INTO complaint_categories (id, name, description, default_department_id, default_sla_days) VALUES
(1, 'HOSTEL', 'Issues related to hostel room allocation, cleanliness, and wardens', 1, 5),
(2, 'MESS', 'Issues related to food quality, mess menu, hygiene, and timing', 2, 3),
(3, 'ACADEMIC', 'Issues related to exam grading, timetable conflicts, and course access', 3, 5),
(4, 'INFRASTRUCTURE', 'Issues related to Wi-Fi, electricity, AC, plumbing, and furniture', 4, 3),
(5, 'OTHER', 'General queries, security, campus transport, and miscellaneous issues', 5, 5)
ON DUPLICATE KEY UPDATE name=VALUES(name), description=VALUES(description), default_department_id=VALUES(default_department_id), default_sla_days=VALUES(default_sla_days);

-- ------------------------------------------------------------
-- 3. Users
-- ------------------------------------------------------------
INSERT INTO users (id, full_name, email, password, role, student_id, department_id, email_verified) VALUES
-- System Admin Accounts
(1, 'System Administrator', 'admin@campus.edu', '$2a$10$LpxwTLEhn7Wv2OaqHtqWIuqiA1YAiTVWuv7Z7Ndzhqv8HXjrknimG', 'ADMIN', NULL, 5, TRUE),
(19, 'System Admin', 'admin.demo@campus.edu', '$2a$10$dVc2As4HE26xUUzxIG.aQepjAj9oPUimb2Lfjpp1lWfjT5XOlxDjK', 'ADMIN', NULL, 5, TRUE),

-- Legacy Staff Members
(2, 'Robert Hostel Officer', 'staff.hostel@campus.edu', '$2a$10$LpxwTLEhn7Wv2OaqHtqWIuqiA1YAiTVWuv7Z7Ndzhqv8HXjrknimG', 'STAFF', NULL, 1, TRUE),
(3, 'Maria Mess Supervisor', 'staff.mess@campus.edu', '$2a$10$LpxwTLEhn7Wv2OaqHtqWIuqiA1YAiTVWuv7Z7Ndzhqv8HXjrknimG', 'STAFF', NULL, 2, TRUE),
(4, 'Prof. Alan Academic Head', 'staff.academic@campus.edu', '$2a$10$LpxwTLEhn7Wv2OaqHtqWIuqiA1YAiTVWuv7Z7Ndzhqv8HXjrknimG', 'STAFF', NULL, 3, TRUE),
(5, 'Engineer David Infra Head', 'staff.infra@campus.edu', '$2a$10$LpxwTLEhn7Wv2OaqHtqWIuqiA1YAiTVWuv7Z7Ndzhqv8HXjrknimG', 'STAFF', NULL, 4, TRUE),

-- Dedicated Demo Staff Accounts
(14, 'Hostel Staff', 'staff.hostel.demo@campus.edu', '$2a$10$qwUrA2YKKEO20P5VmvSf4ej65r4xj./J78nCHe5HW8hElXXNaUM.S', 'STAFF', NULL, 1, TRUE),
(15, 'Academic Staff', 'staff.academic.demo@campus.edu', '$2a$10$qwUrA2YKKEO20P5VmvSf4ej65r4xj./J78nCHe5HW8hElXXNaUM.S', 'STAFF', NULL, 3, TRUE),
(16, 'Infrastructure Staff', 'staff.infrastructure.demo@campus.edu', '$2a$10$qwUrA2YKKEO20P5VmvSf4ej65r4xj./J78nCHe5HW8hElXXNaUM.S', 'STAFF', NULL, 4, TRUE),
(17, 'Mess Staff', 'staff.mess.demo@campus.edu', '$2a$10$qwUrA2YKKEO20P5VmvSf4ej65r4xj./J78nCHe5HW8hElXXNaUM.S', 'STAFF', NULL, 2, TRUE),
(18, 'General Staff', 'staff.general.demo@campus.edu', '$2a$10$qwUrA2YKKEO20P5VmvSf4ej65r4xj./J78nCHe5HW8hElXXNaUM.S', 'STAFF', NULL, 5, TRUE),

-- Legacy Student Accounts
(6, 'Alex Johnson', 'alex.student@campus.edu', '$2a$10$LpxwTLEhn7Wv2OaqHtqWIuqiA1YAiTVWuv7Z7Ndzhqv8HXjrknimG', 'STUDENT', 'STU-2024-001', NULL, TRUE),
(7, 'Sarah Williams', 'sarah.student@campus.edu', '$2a$10$LpxwTLEhn7Wv2OaqHtqWIuqiA1YAiTVWuv7Z7Ndzhqv8HXjrknimG', 'STUDENT', 'STU-2024-002', NULL, TRUE),
(8, 'Michael Brown', 'michael.student@campus.edu', '$2a$10$LpxwTLEhn7Wv2OaqHtqWIuqiA1YAiTVWuv7Z7Ndzhqv8HXjrknimG', 'STUDENT', 'STU-2024-003', NULL, TRUE),

-- 5 Dedicated Student Demo Accounts
(9, 'Rahul Sharma', 'rahul.demo@campus.edu', '$2a$10$ZitFOgX1uOyNp2tb01fiJu3euVI3PNJZaq7AfTyu1mPc2jD2J5wmi', 'STUDENT', 'STU-DEMO-001', NULL, TRUE),
(10, 'Priya Patel', 'priya.demo@campus.edu', '$2a$10$ZitFOgX1uOyNp2tb01fiJu3euVI3PNJZaq7AfTyu1mPc2jD2J5wmi', 'STUDENT', 'STU-DEMO-002', NULL, TRUE),
(11, 'Amit Shah', 'amit.demo@campus.edu', '$2a$10$ZitFOgX1uOyNp2tb01fiJu3euVI3PNJZaq7AfTyu1mPc2jD2J5wmi', 'STUDENT', 'STU-DEMO-003', NULL, TRUE),
(12, 'Neha Joshi', 'neha.demo@campus.edu', '$2a$10$ZitFOgX1uOyNp2tb01fiJu3euVI3PNJZaq7AfTyu1mPc2jD2J5wmi', 'STUDENT', 'STU-DEMO-004', NULL, TRUE),
(13, 'Rohan Mehta', 'rohan.demo@campus.edu', '$2a$10$ZitFOgX1uOyNp2tb01fiJu3euVI3PNJZaq7AfTyu1mPc2jD2J5wmi', 'STUDENT', 'STU-DEMO-005', NULL, TRUE)
ON DUPLICATE KEY UPDATE full_name=VALUES(full_name), password=VALUES(password), role=VALUES(role), department_id=VALUES(department_id), email_verified=VALUES(email_verified);

-- ------------------------------------------------------------
-- 3.1 Faculty & Staff Directory (Unified Staff Records)
-- ------------------------------------------------------------
INSERT INTO faculty (id, faculty_id, full_name, email, category, phone, department_id, designation, assigned_area, specialization, shift, work_type, office_section, additional_notes, is_active) VALUES
-- Academic / Faculty
(1, 'FAC-CS-101', 'Dr. Robert Smith', 'robert.smith@campus.edu', 'Academic / Faculty', '+91 98765 43210', 3, 'Professor', NULL, 'Artificial Intelligence', NULL, NULL, NULL, NULL, TRUE),
(2, 'FAC-CS-102', 'Dr. Emily Davis', 'emily.davis@campus.edu', 'Academic / Faculty', '+91 98765 43211', 3, 'Associate Professor', NULL, 'VLSI & Circuit Design', NULL, NULL, NULL, NULL, TRUE),
(3, 'FAC-EE-201', 'Prof. Michael Chang', 'michael.chang@campus.edu', 'Academic / Faculty', '+91 98765 43212', 3, 'Assistant Professor', NULL, 'Renewable Energy', NULL, NULL, NULL, NULL, TRUE),
(4, 'FAC-ME-301', 'Dr. Sarah Connor', 'sarah.connor@campus.edu', 'Academic / Faculty', '+91 98765 43213', 3, 'Assistant Professor', NULL, 'Robotics & Automation', NULL, NULL, NULL, NULL, FALSE),
(5, 'FAC-ADM-401', 'Dr. James Wilson', 'james.wilson@campus.edu', 'Academic / Faculty', '+91 98765 43214', 5, 'Professor & Dean', NULL, 'Academic Governance', NULL, NULL, NULL, NULL, TRUE),

-- Hostel Staff
(6, 'HST-BH1-01', 'Ramesh Patel', 'ramesh.patel@campus.edu', 'Hostel Staff', '+91 98765 11101', 1, 'Warden', 'Boys Hostel 1 (Aravali)', NULL, 'Day Shift', NULL, NULL, NULL, TRUE),
(7, 'HST-GH2-02', 'Sunita Deshmukh', 'sunita.d@campus.edu', 'Hostel Staff', '+91 98765 11102', 1, 'Chief Resident Warden', 'Girls Hostel 2 (Kaveri)', NULL, 'Night Shift', NULL, NULL, NULL, TRUE),
(8, 'HST-BH3-03', 'Suresh Verma', 'suresh.verma@campus.edu', 'Hostel Staff', '+91 98765 11103', 1, 'Caretaker', 'Boys Hostel 3 (Vindhya)', NULL, 'Rotational', NULL, NULL, NULL, TRUE),

-- Mess Staff
(9, 'MSS-C1-01', 'Jagdish Prasad', 'jagdish.mess@campus.edu', 'Mess Staff', '+91 98765 22201', 2, 'Mess Manager', 'Central Dining Hall 1', NULL, 'Morning Shift', NULL, NULL, NULL, TRUE),
(10, 'MSS-C2-02', 'Kamlesh Gurjar', 'kamlesh.chef@campus.edu', 'Mess Staff', '+91 98765 22202', 2, 'Cook', 'North Campus Dining Hall', NULL, 'Full Day', NULL, NULL, NULL, TRUE),

-- Infrastructure Staff
(11, 'INF-EL-01', 'Anil Verma', 'anil.elec@campus.edu', 'Infrastructure Staff', '+91 98765 33301', 4, 'Maintenance Staff', 'Campus Power Substation', NULL, 'Day Shift', 'Electrician', NULL, NULL, TRUE),
(12, 'INF-PL-02', 'Ramakant Yadav', 'ramakant.water@campus.edu', 'Infrastructure Staff', '+91 98765 33302', 4, 'Maintenance Staff', 'Hostel Water Tank Line', NULL, 'General Shift', 'Plumber', NULL, NULL, TRUE),

-- General Administration
(13, 'ADM-OFF-01', 'Geeta Sharma', 'geeta.registrar@campus.edu', 'General Administration', '+91 98765 44401', 5, 'Administrative Officer', NULL, NULL, NULL, NULL, 'Academic Registry', NULL, TRUE),

-- Other Staff
(14, 'OTH-SEC-01', 'Col. R. S. Bhullar', 'security.head@campus.edu', 'Other Staff', '+91 98765 55501', 5, 'Chief Security Officer', 'Main Gate & Perimeter', NULL, NULL, NULL, NULL, 'Manages 24x7 security personnel', TRUE)
ON DUPLICATE KEY UPDATE full_name=VALUES(full_name), email=VALUES(email), category=VALUES(category), department_id=VALUES(department_id), designation=VALUES(designation), is_active=VALUES(is_active);

-- ------------------------------------------------------------
-- 4. Complaints (Legacy + 15 Dedicated Demo Complaints)
-- ------------------------------------------------------------
INSERT INTO complaints 
(id, ticket_number, student_id, category_id, department_id, faculty_id, subtype, title, description, priority, status, resolution_remarks, resolved_at, is_escalated, escalated_at, created_at, updated_at) 
VALUES
-- Legacy seed complaints
(1, 'CG-202609-0001', 6, 4, 4, NULL, NULL, 'Wi-Fi Connection Dropping in Block C', 'The Wi-Fi router on the 3rd floor of Hostel Block C disconnects constantly every evening between 7 PM and 10 PM during study hours.', 'HIGH', 'RESOLVED', 'Replaced faulty access point router on 3rd floor. Connection verified stable.', '2026-09-15 14:30:00', FALSE, NULL, '2026-09-10 09:15:00', '2026-09-15 14:30:00'),
(2, 'CG-202609-0002', 6, 2, 2, NULL, NULL, 'Uncooked Food Served in Mess 2', 'Dinner served on Monday included undercooked rice and cold soup. Please inspect food quality control.', 'HIGH', 'IN_PROGRESS', NULL, NULL, FALSE, NULL, '2026-09-14 20:00:00', '2026-09-15 10:00:00'),
(3, 'CG-202609-0003', 7, 1, 1, NULL, NULL, 'Water Leakage in Room 204 Bathroom', 'The tap in Room 204 bathroom is continuously leaking water, causing floor flooding.', 'MEDIUM', 'ASSIGNED', NULL, NULL, FALSE, NULL, '2026-09-16 11:00:00', '2026-09-16 11:00:00'),
(4, 'CG-202609-0004', 8, 3, 3, 1, 'Complaint Against Faculty', 'Grade Correction Request for CS301', 'Midterm marks for CS301 were miscalculated in the online portal compared to the marked answer sheet.', 'MEDIUM', 'IN_PROGRESS', NULL, NULL, TRUE, '2026-09-08 00:00:00', '2026-09-01 10:00:00', '2026-09-08 00:00:00'),

-- 15 Dedicated Demo Complaints (Rahul Sharma: 5 & 6)
(5, 'CG-202609-1001', 9, 1, 1, NULL, NULL, 'Water Leakage in Hostel Room', 'There is continuous water leakage from the ceiling of my hostel room. The floor becomes wet and it is difficult to use the room safely. Please resolve this issue as soon as possible.', 'HIGH', 'ASSIGNED', NULL, NULL, FALSE, NULL, '2026-09-20 10:00:00', '2026-09-20 10:00:00'),
(6, 'CG-202609-1002', 9, 1, 1, NULL, NULL, 'Hostel Room Fan Not Working', 'The ceiling fan in my hostel room has stopped working. Please arrange maintenance at the earliest.', 'MEDIUM', 'IN_PROGRESS', NULL, NULL, FALSE, NULL, '2026-09-21 11:30:00', '2026-09-22 09:00:00'),

-- Priya Patel (7, 8, 9)
(7, 'CG-202609-1003', 10, 3, 3, 2, 'Complaint Against Faculty', 'Unable to Access Semester Result', 'I am unable to access my semester result from the student portal. The result page shows an error whenever I try to open it. Please check and resolve the issue.', 'MEDIUM', 'RESOLVED', 'Portal database query optimized and student result view updated.', '2026-09-24 16:00:00', FALSE, NULL, '2026-09-22 14:00:00', '2026-09-24 16:00:00'),
(8, 'CG-202609-1004', 10, 3, 3, NULL, 'General Academic Issue', 'Assignment Submission Portal Error', 'The assignment submission portal is showing an error when I try to upload my assignment. Please check the issue.', 'HIGH', 'ESCALATED', NULL, NULL, TRUE, '2026-09-20 00:00:00', '2026-09-12 09:00:00', '2026-09-20 00:00:00'),
(9, 'CG-202609-1005', 10, 3, 3, 3, 'Complaint Against Faculty', 'Incorrect Attendance Display', 'My attendance percentage appears incorrect in the student portal. Please verify the attendance record.', 'MEDIUM', 'ASSIGNED', NULL, NULL, FALSE, NULL, '2026-09-25 15:30:00', '2026-09-25 15:30:00'),

-- Amit Shah (10, 11, 12)
(10, 'CG-202609-1006', 11, 4, 4, NULL, NULL, 'Broken Classroom Projector', 'The projector in our classroom is not working during lectures. Please arrange inspection and repair.', 'HIGH', 'IN_PROGRESS', NULL, NULL, FALSE, NULL, '2026-09-23 09:15:00', '2026-09-24 10:00:00'),
(11, 'CG-202609-1007', 11, 4, 4, NULL, NULL, 'Classroom Lights Not Working', 'Several lights in the classroom are not functioning, making it difficult to read during lectures.', 'MEDIUM', 'RESOLVED', 'Fitted new LED bulb tubes in classroom 201.', '2026-09-26 11:30:00', FALSE, NULL, '2026-09-24 14:00:00', '2026-09-26 11:30:00'),
(12, 'CG-202609-1008', 11, 4, 4, NULL, NULL, 'Damaged Classroom Chair', 'One of the classroom chairs is damaged and needs to be repaired or replaced.', 'LOW', 'RESOLVED', 'Replaced broken wooden chair with new ergonomic seat in LH-3.', '2026-09-27 15:00:00', FALSE, NULL, '2026-09-25 10:00:00', '2026-09-27 15:00:00'),

-- Neha Joshi (13, 14, 15)
(13, 'CG-202609-1009', 12, 2, 2, NULL, NULL, 'Poor Food Quality in Mess', 'The quality of food served in the hostel mess has been poor for the last few days. Please inspect the issue.', 'HIGH', 'RESOLVED', 'Mess vendor inspected by mess committee; fresh batch ingredient suppliers mandated.', '2026-09-25 18:00:00', FALSE, NULL, '2026-09-21 19:00:00', '2026-09-25 18:00:00'),
(14, 'CG-202609-1010', 12, 2, 2, NULL, NULL, 'Mess Water Cooler Not Working', 'The drinking water cooler in the mess is not working properly. Please arrange maintenance.', 'HIGH', 'IN_PROGRESS', NULL, NULL, FALSE, NULL, '2026-09-26 12:00:00', '2026-09-27 09:00:00'),
(15, 'CG-202609-1011', 12, 2, 2, NULL, NULL, 'Delay in Mess Service', 'There is frequent delay in food service during dinner hours. Please look into the issue.', 'LOW', 'ASSIGNED', NULL, NULL, FALSE, NULL, '2026-09-27 20:00:00', '2026-09-27 20:00:00'),

-- Rohan Mehta (16, 17, 18, 19)
(16, 'CG-202609-1012', 13, 5, 5, NULL, NULL, 'Campus Wi-Fi Connectivity Issue', 'Campus Wi-Fi connectivity is unstable in several areas and frequently disconnects during use.', 'MEDIUM', 'RESOLVED', 'General administration notified IT cell; bandwidth upgraded on main campus backbone.', '2026-09-26 17:00:00', FALSE, NULL, '2026-09-22 11:00:00', '2026-09-26 17:00:00'),
(17, 'CG-202609-1013', 13, 5, 5, NULL, NULL, 'Student ID Card Issue', 'My student ID card is not working properly at the campus access point. Please help resolve the issue.', 'MEDIUM', 'IN_PROGRESS', NULL, NULL, FALSE, NULL, '2026-09-26 14:00:00', '2026-09-27 10:30:00'),
(18, 'CG-202609-1014', 13, 5, 5, NULL, NULL, 'General Campus Maintenance Request', 'There is a general maintenance issue in a common campus area that requires attention.', 'LOW', 'ASSIGNED', NULL, NULL, FALSE, NULL, '2026-09-27 16:00:00', '2026-09-27 16:00:00'),
(19, 'CG-202609-1015', 13, 5, 5, NULL, NULL, 'Urgent Campus Facility Issue', 'An urgent facility-related issue requires attention from the responsible campus administration team.', 'URGENT', 'ASSIGNED', NULL, NULL, FALSE, NULL, '2026-09-28 08:00:00', '2026-09-28 08:00:00')
ON DUPLICATE KEY UPDATE title=VALUES(title), description=VALUES(description), priority=VALUES(priority), status=VALUES(status), resolution_remarks=VALUES(resolution_remarks), resolved_at=VALUES(resolved_at), is_escalated=VALUES(is_escalated), escalated_at=VALUES(escalated_at), faculty_id=VALUES(faculty_id), subtype=VALUES(subtype);

-- ------------------------------------------------------------
-- 5. Status History
-- ------------------------------------------------------------
INSERT INTO status_history (complaint_id, previous_status, new_status, changed_by_user_id, remarks, created_at) VALUES
-- Legacy status history
(1, NULL, 'RAISED', 6, 'Complaint submitted by student', '2026-09-10 09:15:00'),
(1, 'RAISED', 'ASSIGNED', 1, 'Auto-routed to Infrastructure Department', '2026-09-10 09:15:05'),
(1, 'ASSIGNED', 'IN_PROGRESS', 5, 'Technician assigned to inspect router', '2026-09-11 10:00:00'),
(1, 'IN_PROGRESS', 'RESOLVED', 5, 'Replaced faulty access point router on 3rd floor. Connection verified stable.', '2026-09-15 14:30:00'),

(2, NULL, 'RAISED', 6, 'Complaint submitted by student', '2026-09-14 20:00:00'),
(2, 'RAISED', 'ASSIGNED', 1, 'Auto-routed to Mess Department', '2026-09-14 20:00:05'),
(2, 'ASSIGNED', 'IN_PROGRESS', 3, 'Inspecting mess kitchen quality standards', '2026-09-15 10:00:00'),

(3, NULL, 'RAISED', 7, 'Complaint submitted by student', '2026-09-16 11:00:00'),
(3, 'RAISED', 'ASSIGNED', 1, 'Auto-routed to Hostel Department', '2026-09-16 11:00:05'),

(4, NULL, 'RAISED', 8, 'Complaint submitted by student', '2026-09-01 10:00:00'),
(4, 'RAISED', 'ASSIGNED', 1, 'Auto-routed to Academic Department', '2026-09-01 10:00:05'),
(4, 'ASSIGNED', 'IN_PROGRESS', 4, 'Under review by course instructor', '2026-09-02 11:00:00'),
(4, 'IN_PROGRESS', 'ESCALATED', 1, 'Auto-escalated by system scheduler: SLA of 5 days exceeded', '2026-09-08 00:00:00'),

-- Complaint 5: Rahul - Hostel Water Leakage (ASSIGNED)
(5, NULL, 'RAISED', 9, 'Complaint submitted by student', '2026-09-20 10:00:00'),
(5, 'RAISED', 'ASSIGNED', 14, 'Auto-routed to Hostel Department', '2026-09-20 10:00:05'),

-- Complaint 6: Rahul - Hostel Fan (IN_PROGRESS)
(6, NULL, 'RAISED', 9, 'Complaint submitted by student', '2026-09-21 11:30:00'),
(6, 'RAISED', 'ASSIGNED', 14, 'Auto-routed to Hostel Department', '2026-09-21 11:30:05'),
(6, 'ASSIGNED', 'IN_PROGRESS', 14, 'Staff has started investigating the complaint and the electrician team has been informed.', '2026-09-22 09:00:00'),

-- Complaint 7: Priya - Academic Semester Result (RESOLVED)
(7, NULL, 'RAISED', 10, 'Complaint submitted by student', '2026-09-22 14:00:00'),
(7, 'RAISED', 'ASSIGNED', 15, 'Auto-routed to Academic Department', '2026-09-22 14:00:05'),
(7, 'ASSIGNED', 'IN_PROGRESS', 15, 'Staff verifying student exam database record.', '2026-09-23 10:00:00'),
(7, 'IN_PROGRESS', 'RESOLVED', 15, 'Portal database query optimized and student result view updated.', '2026-09-24 16:00:00'),

-- Complaint 8: Priya - Assignment Portal Error (ESCALATED SLA BREACH)
(8, NULL, 'RAISED', 10, 'Complaint submitted by student', '2026-09-12 09:00:00'),
(8, 'RAISED', 'ASSIGNED', 15, 'Auto-routed to Academic Department', '2026-09-12 09:00:05'),
(8, 'ASSIGNED', 'IN_PROGRESS', 15, 'Staff reviewing server upload module.', '2026-09-13 10:00:00'),
(8, 'IN_PROGRESS', 'ESCALATED', 19, 'Auto-escalated by system scheduler: SLA of 5 days exceeded', '2026-09-20 00:00:00'),

-- Complaint 9: Priya - Incorrect Attendance Display (ASSIGNED)
(9, NULL, 'RAISED', 10, 'Complaint submitted by student', '2026-09-25 15:30:00'),
(9, 'RAISED', 'ASSIGNED', 15, 'Auto-routed to Academic Department', '2026-09-25 15:30:05'),

-- Complaint 10: Amit - Broken Projector (IN_PROGRESS)
(10, NULL, 'RAISED', 11, 'Complaint submitted by student', '2026-09-23 09:15:00'),
(10, 'RAISED', 'ASSIGNED', 16, 'Auto-routed to Infrastructure Department', '2026-09-23 09:15:05'),
(10, 'ASSIGNED', 'IN_PROGRESS', 16, 'Technician dispatched for projector lens inspection.', '2026-09-24 10:00:00'),

-- Complaint 11: Amit - Classroom Lights (RESOLVED)
(11, NULL, 'RAISED', 11, 'Complaint submitted by student', '2026-09-24 14:00:00'),
(11, 'RAISED', 'ASSIGNED', 16, 'Auto-routed to Infrastructure Department', '2026-09-24 14:00:05'),
(11, 'ASSIGNED', 'IN_PROGRESS', 16, 'Electrician assigned to replace bulbs.', '2026-09-25 09:00:00'),
(11, 'IN_PROGRESS', 'RESOLVED', 16, 'Fitted new LED bulb tubes in classroom 201.', '2026-09-26 11:30:00'),

-- Complaint 12: Amit - Damaged Chair (RESOLVED WITHOUT FEEDBACK)
(12, NULL, 'RAISED', 11, 'Complaint submitted by student', '2026-09-25 10:00:00'),
(12, 'RAISED', 'ASSIGNED', 16, 'Auto-routed to Infrastructure Department', '2026-09-25 10:00:05'),
(12, 'ASSIGNED', 'IN_PROGRESS', 16, 'Furniture maintenance team alerted.', '2026-09-26 10:00:00'),
(12, 'IN_PROGRESS', 'RESOLVED', 16, 'Replaced broken wooden chair with new ergonomic seat in LH-3.', '2026-09-27 15:00:00'),

-- Complaint 13: Neha - Poor Food Quality (RESOLVED)
(13, NULL, 'RAISED', 12, 'Complaint submitted by student', '2026-09-21 19:00:00'),
(13, 'RAISED', 'ASSIGNED', 17, 'Auto-routed to Mess Department', '2026-09-21 19:00:05'),
(13, 'ASSIGNED', 'IN_PROGRESS', 17, 'Mess supervisor conducting kitchen audit.', '2026-09-22 10:00:00'),
(13, 'IN_PROGRESS', 'RESOLVED', 17, 'Mess vendor inspected by mess committee; fresh batch ingredient suppliers mandated.', '2026-09-25 18:00:00'),

-- Complaint 14: Neha - Mess Water Cooler (IN_PROGRESS)
(14, NULL, 'RAISED', 12, 'Complaint submitted by student', '2026-09-26 12:00:00'),
(14, 'RAISED', 'ASSIGNED', 17, 'Auto-routed to Mess Department', '2026-09-26 12:00:05'),
(14, 'ASSIGNED', 'IN_PROGRESS', 17, 'Plumber and cooling technician repairing compressor.', '2026-09-27 09:00:00'),

-- Complaint 15: Neha - Mess Delay (ASSIGNED)
(15, NULL, 'RAISED', 12, 'Complaint submitted by student', '2026-09-27 20:00:00'),
(15, 'RAISED', 'ASSIGNED', 17, 'Auto-routed to Mess Department', '2026-09-27 20:00:05'),

-- Complaint 16: Rohan - Wi-Fi Connectivity (RESOLVED)
(16, NULL, 'RAISED', 13, 'Complaint submitted by student', '2026-09-22 11:00:00'),
(16, 'RAISED', 'ASSIGNED', 18, 'Auto-routed to General Administration', '2026-09-22 11:00:05'),
(16, 'ASSIGNED', 'IN_PROGRESS', 18, 'IT infrastructure task force assigned.', '2026-09-23 09:00:00'),
(16, 'IN_PROGRESS', 'RESOLVED', 18, 'General administration notified IT cell; bandwidth upgraded on main campus backbone.', '2026-09-26 17:00:00'),

-- Complaint 17: Rohan - Student ID Card (IN_PROGRESS)
(17, NULL, 'RAISED', 13, 'Complaint submitted by student', '2026-09-26 14:00:00'),
(17, 'RAISED', 'ASSIGNED', 18, 'Auto-routed to General Administration', '2026-09-26 14:00:05'),
(17, 'ASSIGNED', 'IN_PROGRESS', 18, 'Admin desk re-encoding RFID chip.', '2026-09-27 10:30:00'),

-- Complaint 18: Rohan - Campus Maintenance (ASSIGNED)
(18, NULL, 'RAISED', 13, 'Complaint submitted by student', '2026-09-27 16:00:00'),
(18, 'RAISED', 'ASSIGNED', 18, 'Auto-routed to General Administration', '2026-09-27 16:00:05'),

-- Complaint 19: Rohan - Urgent Facility Issue (ASSIGNED)
(19, NULL, 'RAISED', 13, 'Complaint submitted by student', '2026-09-28 08:00:00'),
(19, 'RAISED', 'ASSIGNED', 18, 'Auto-routed to General Administration', '2026-09-28 08:00:05');

-- ------------------------------------------------------------
-- 6. Sample Feedback (Note: Complaint 12 left WITHOUT feedback for manual UI testing!)
-- ------------------------------------------------------------
INSERT INTO feedback (complaint_id, student_id, rating, comments, created_at) VALUES
(1, 6, 5, 'Prompt resolution! The new Wi-Fi router works great without any drops. Thank you.', '2026-09-15 16:00:00'),
(7, 10, 5, 'The semester result page issue was resolved quickly. Thank you!', '2026-09-24 17:00:00'),
(11, 11, 4, 'Classroom lights fixed. Good response time by the maintenance staff.', '2026-09-26 14:00:00'),
(13, 12, 3, 'Mess food quality improved after inspection, but still needs periodic checks.', '2026-09-25 19:30:00'),
(16, 13, 5, 'Wi-Fi access point fixed in general block. Excellent connectivity now!', '2026-09-26 18:00:00')
ON DUPLICATE KEY UPDATE rating=VALUES(rating), comments=VALUES(comments);

-- ------------------------------------------------------------
-- 7. Sample Notifications
-- ------------------------------------------------------------
INSERT INTO notifications (user_id, title, message, reference_id, is_read, created_at) VALUES
-- Admin Notifications
(1, 'Complaint Escalated Alert', 'Complaint CG-202609-0004 has exceeded SLA threshold and was automatically escalated.', 4, FALSE, '2026-09-08 00:00:00'),
(19, 'SLA Escalation Breach Alert', 'Complaint CG-202609-1004 (Assignment Submission Portal Error) has exceeded SLA threshold of 5 days.', 8, FALSE, '2026-09-20 00:00:00'),

-- Student Notifications
(9, 'Complaint In Progress', 'Your complaint CG-202609-1002 (Hostel Room Fan Not Working) is now IN_PROGRESS.', 6, FALSE, '2026-09-22 09:00:00'),
(10, 'Complaint Resolved', 'Your complaint CG-202609-1003 (Unable to Access Semester Result) has been resolved.', 7, TRUE, '2026-09-24 16:00:00'),
(11, 'Complaint Resolved', 'Your complaint CG-202609-1007 (Classroom Lights Not Working) has been resolved.', 11, FALSE, '2026-09-26 11:30:00'),
(11, 'Complaint Resolved', 'Your complaint CG-202609-1008 (Damaged Classroom Chair) has been resolved.', 12, FALSE, '2026-09-27 15:00:00'),
(12, 'Complaint Resolved', 'Your complaint CG-202609-1009 (Poor Food Quality in Mess) has been resolved.', 13, TRUE, '2026-09-25 18:00:00'),
(13, 'Complaint Resolved', 'Your complaint CG-202609-1012 (Campus Wi-Fi Connectivity Issue) has been resolved.', 16, TRUE, '2026-09-26 17:00:00'),

-- Staff Notifications
(14, 'New Complaint Assigned', 'Complaint CG-202609-1001 assigned to Hostel Department.', 5, TRUE, '2026-09-20 10:00:05'),
(15, 'New Complaint Assigned', 'Complaint CG-202609-1005 assigned to Academic Department.', 9, FALSE, '2026-09-25 15:30:05'),
(16, 'New Complaint Assigned', 'Complaint CG-202609-1006 assigned to Infrastructure Department.', 10, TRUE, '2026-09-23 09:15:05'),
(17, 'New Complaint Assigned', 'Complaint CG-202609-1010 assigned to Mess Department.', 14, TRUE, '2026-09-26 12:00:05'),
(18, 'New Complaint Assigned', 'Complaint CG-202609-1015 assigned to General Administration.', 19, FALSE, '2026-09-28 08:00:05');
