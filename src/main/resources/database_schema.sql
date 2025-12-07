-- File: src/main/resources/database_schema.sql
-- Chatbot Hỗ trợ Học tập Sinh viên CNTT - Database Schema
-- Phiên bản: 1.0.0
-- Tác giả: Student Chatbot Team
-- Ngày tạo: 2024-01-01

-- ===========================================
-- TẠO DATABASE
-- ===========================================
CREATE DATABASE IF NOT EXISTS student_chatbot
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE student_chatbot;

-- ===========================================
-- TẠO BẢNG: students (Sinh viên)
-- ===========================================
CREATE TABLE IF NOT EXISTS students (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'ID tự động tăng',
    student_code VARCHAR(50) UNIQUE NOT NULL COMMENT 'Mã sinh viên (duy nhất)',
    full_name VARCHAR(255) NOT NULL COMMENT 'Họ và tên đầy đủ',
    major VARCHAR(255) DEFAULT 'Công nghệ thông tin' COMMENT 'Ngành học',
    course VARCHAR(50) DEFAULT 'K20' COMMENT 'Khóa học (VD: K20, K21)',
    current_semester INT DEFAULT 1 COMMENT 'Kỳ học hiện tại',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Thời gian tạo',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Thời gian cập nhật',

    -- Indexes
    INDEX idx_student_code (student_code),
    INDEX idx_major (major),
    INDEX idx_course (course)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='Bảng lưu thông tin sinh viên';

-- ===========================================
-- TẠO BẢNG: subjects (Môn học)
-- ===========================================
CREATE TABLE IF NOT EXISTS subjects (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'ID tự động tăng',
    student_id BIGINT NOT NULL COMMENT 'ID sinh viên (khóa ngoại)',
    subject_code VARCHAR(50) NOT NULL COMMENT 'Mã môn học',
    subject_name VARCHAR(255) NOT NULL COMMENT 'Tên môn học',
    credits INT NOT NULL DEFAULT 3 COMMENT 'Số tín chỉ',
    semester INT NOT NULL DEFAULT 1 COMMENT 'Kỳ học dự kiến',
    subject_type ENUM('BẮT_BUỘC', 'TỰ_CHỌN') NOT NULL DEFAULT 'BẮT_BUỘC' COMMENT 'Loại môn học',
    prerequisite VARCHAR(500) NULL COMMENT 'Môn tiên quyết (mã môn)',
    status ENUM('ĐÃ_HỌC', 'CHƯA_HỌC') NOT NULL DEFAULT 'CHƯA_HỌC' COMMENT 'Trạng thái môn học',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Thời gian tạo',

    -- Khóa ngoại
    CONSTRAINT fk_subject_student FOREIGN KEY (student_id)
        REFERENCES students(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,

    -- Indexes
    INDEX idx_student_id (student_id),
    INDEX idx_subject_code (subject_code),
    INDEX idx_semester (semester),
    INDEX idx_status (status),
    INDEX idx_subject_type (subject_type),
    INDEX idx_prerequisite (prerequisite)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='Bảng lưu thông tin môn học của sinh viên';

-- ===========================================
-- TẠO BẢNG: semester_schedule (Lịch học kỳ)
-- ===========================================
CREATE TABLE IF NOT EXISTS semester_schedule (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'ID tự động tăng',
    academic_year VARCHAR(50) NOT NULL COMMENT 'Năm học (VD: 2024-2025)',
    semester INT NOT NULL COMMENT 'Kỳ học',
    subject_code VARCHAR(50) NOT NULL COMMENT 'Mã môn học',
    subject_name VARCHAR(255) NOT NULL COMMENT 'Tên môn học',
    schedule_group VARCHAR(50) NULL COMMENT 'Nhóm lớp',
    max_students INT DEFAULT 50 COMMENT 'Số sinh viên tối đa',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Thời gian tạo',

    -- Indexes
    INDEX idx_semester (semester),
    INDEX idx_subject_code (subject_code),
    INDEX idx_academic_year (academic_year),
    INDEX idx_schedule_group (schedule_group)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='Bảng lưu lịch học các kỳ';

-- ===========================================
-- TẠO BẢNG: chat_history (Lịch sử chat)
-- ===========================================
CREATE TABLE IF NOT EXISTS chat_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'ID tự động tăng',
    student_id BIGINT NOT NULL COMMENT 'ID sinh viên (khóa ngoại)',
    user_message TEXT NOT NULL COMMENT 'Tin nhắn người dùng',
    bot_response TEXT NOT NULL COMMENT 'Phản hồi của bot',
    file_references TEXT NULL COMMENT 'Tham chiếu đến file (nếu có)',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Thời gian tạo',

    -- Khóa ngoại
    CONSTRAINT fk_chat_student FOREIGN KEY (student_id)
        REFERENCES students(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,

    -- Indexes
    INDEX idx_student_id (student_id),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='Bảng lưu lịch sử chat';

-- ===========================================
-- TẠO BẢNG: uploaded_files (File đã upload)
-- ===========================================
CREATE TABLE IF NOT EXISTS uploaded_files (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'ID tự động tăng',
    student_id BIGINT NOT NULL COMMENT 'ID sinh viên (khóa ngoại)',
    file_name VARCHAR(255) NOT NULL COMMENT 'Tên file',
    file_type VARCHAR(50) NOT NULL COMMENT 'Loại file (student/schedule)',
    file_path VARCHAR(500) NULL COMMENT 'Đường dẫn file',
    original_name VARCHAR(255) NOT NULL COMMENT 'Tên file gốc',
    file_size BIGINT DEFAULT 0 COMMENT 'Kích thước file (bytes)',
    upload_status ENUM('SUCCESS', 'FAILED', 'PROCESSING') DEFAULT 'PROCESSING' COMMENT 'Trạng thái upload',
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Thời gian upload',

    -- Khóa ngoại
    CONSTRAINT fk_file_student FOREIGN KEY (student_id)
        REFERENCES students(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,

    -- Indexes
    INDEX idx_student_id (student_id),
    INDEX idx_file_type (file_type),
    INDEX idx_upload_status (upload_status),
    INDEX idx_uploaded_at (uploaded_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='Bảng lưu thông tin file đã upload';

-- ===========================================
-- DỮ LIỆU MẪU (TEST DATA)
-- ===========================================

-- Thêm sinh viên mẫu
INSERT INTO students (student_code, full_name, major, course, current_semester) VALUES
('IT001', 'Nguyễn Văn An', 'Công nghệ thông tin', 'K20', 3),
('IT002', 'Trần Thị Bình', 'Khoa học máy tính', 'K21', 2),
('IT003', 'Lê Văn Cường', 'Hệ thống thông tin', 'K20', 4),
('IT004', 'Phạm Thị Dung', 'Mạng máy tính', 'K22', 1),
('IT005', 'Hoàng Văn Em', 'An toàn thông tin', 'K21', 3);

-- Thêm môn học cho sinh viên IT001
INSERT INTO subjects (student_id, subject_code, subject_name, credits, semester, subject_type, prerequisite, status) VALUES
(1, 'IT101', 'Toán cao cấp', 3, 1, 'BẮT_BUỘC', NULL, 'ĐÃ_HỌC'),
(1, 'IT102', 'Lập trình C++', 4, 1, 'BẮT_BUỘC', NULL, 'ĐÃ_HỌC'),
(1, 'IT103', 'Cấu trúc dữ liệu', 3, 2, 'BẮT_BUỘC', 'IT102', 'ĐÃ_HỌC'),
(1, 'IT104', 'Giải thuật', 4, 2, 'BẮT_BUỘC', 'IT103', 'CHƯA_HỌC'),
(1, 'IT201', 'Cơ sở dữ liệu', 3, 3, 'BẮT_BUỘC', NULL, 'CHƯA_HỌC'),
(1, 'IT202', 'Lập trình Web', 3, 3, 'BẮT_BUỘC', 'IT102', 'CHƯA_HỌC'),
(1, 'IT301', 'Trí tuệ nhân tạo', 3, 4, 'TỰ_CHỌN', 'IT104', 'CHƯA_HỌC'),
(1, 'IT302', 'Machine Learning', 3, 4, 'TỰ_CHỌN', 'IT104', 'CHƯA_HỌC'),
(1, 'IT401', 'Đồ án tốt nghiệp', 10, 8, 'BẮT_BUỘC', NULL, 'CHƯA_HỌC');

-- Thêm môn học cho sinh viên IT002
INSERT INTO subjects (student_id, subject_code, subject_name, credits, semester, subject_type, prerequisite, status) VALUES
(2, 'CS101', 'Nhập môn lập trình', 3, 1, 'BẮT_BUỘC', NULL, 'ĐÃ_HỌC'),
(2, 'CS102', 'Toán rời rạc', 3, 1, 'BẮT_BUỘC', NULL, 'ĐÃ_HỌC'),
(2, 'CS201', 'Cấu trúc dữ liệu và giải thuật', 4, 2, 'BẮT_BUỘC', 'CS101', 'ĐÃ_HỌC'),
(2, 'CS202', 'Lập trình hướng đối tượng', 3, 2, 'BẮT_BUỘC', 'CS101', 'CHƯA_HỌC');

-- Thêm lịch học kỳ
INSERT INTO semester_schedule (academic_year, semester, subject_code, subject_name, schedule_group, max_students) VALUES
('2024-2025', 3, 'IT201', 'Cơ sở dữ liệu', '01', 50),
('2024-2025', 3, 'IT202', 'Lập trình Web', '01', 45),
('2024-2025', 3, 'IT104', 'Giải thuật', '02', 50),
('2024-2025', 3, 'CS202', 'Lập trình hướng đối tượng', '03', 40),
('2024-2025', 4, 'IT301', 'Trí tuệ nhân tạo', '01', 40),
('2024-2025', 4, 'IT302', 'Machine Learning', '02', 35),
('2024-2025', 4, 'IT401', 'Đồ án tốt nghiệp', 'A', 30),
('2024-2025', 4, 'IT402', 'Deep Learning', '01', 35);

-- Thêm lịch sử chat mẫu
INSERT INTO chat_history (student_id, user_message, bot_response, created_at) VALUES
(1, 'Xin chào', 'Xin chào Nguyễn Văn An! Tôi có thể giúp gì cho bạn về lộ trình học tập?', '2024-01-15 09:00:00'),
(1, 'Kỳ sau tôi học môn gì?', 'Dựa trên kết quả học tập, kỳ sau bạn có thể học: 1. Cơ sở dữ liệu, 2. Lập trình Web, 3. Giải thuật', '2024-01-15 09:05:00'),
(2, 'Tôi thiếu môn bắt buộc nào?', 'Bạn còn thiếu môn bắt buộc: Lập trình hướng đối tượng', '2024-01-15 10:00:00');

-- ===========================================
-- STORED PROCEDURES & FUNCTIONS
-- ===========================================

-- Hàm tính tổng số tín chỉ đã học của sinh viên
DELIMITER $$

CREATE FUNCTION fn_calculate_completed_credits(p_student_id BIGINT)
RETURNS INT
READS SQL DATA
BEGIN
    DECLARE total_credits INT;

    SELECT SUM(credits) INTO total_credits
    FROM subjects
    WHERE student_id = p_student_id AND status = 'ĐÃ_HỌC';

    RETURN IFNULL(total_credits, 0);
END$$

DELIMITER ;

-- Hàm tính số môn còn thiếu
DELIMITER $$

CREATE FUNCTION fn_count_missing_subjects(p_student_id BIGINT)
RETURNS INT
READS SQL DATA
BEGIN
    DECLARE missing_count INT;

    SELECT COUNT(*) INTO missing_count
    FROM subjects
    WHERE student_id = p_student_id
      AND status = 'CHƯA_HỌC'
      AND subject_type = 'BẮT_BUỘC';

    RETURN IFNULL(missing_count, 0);
END$$

DELIMITER ;

-- Procedure lấy thông tin học tập sinh viên
DELIMITER $$

CREATE PROCEDURE sp_get_student_progress(IN p_student_id BIGINT)
BEGIN
    SELECT
        s.student_code,
        s.full_name,
        s.major,
        s.course,
        s.current_semester,
        fn_calculate_completed_credits(p_student_id) as completed_credits,
        fn_count_missing_subjects(p_student_id) as missing_subjects,
        (SELECT COUNT(*) FROM subjects WHERE student_id = p_student_id) as total_subjects,
        (SELECT COUNT(*) FROM subjects WHERE student_id = p_student_id AND status = 'ĐÃ_HỌC') as completed_subjects
    FROM students s
    WHERE s.id = p_student_id;
END$$

DELIMITER ;

-- Procedure lấy môn học đề xuất cho kỳ tiếp theo
DELIMITER $$

CREATE PROCEDURE sp_get_recommended_subjects(IN p_student_id BIGINT)
BEGIN
    DECLARE v_next_semester INT;

    -- Lấy kỳ tiếp theo của sinh viên
    SELECT COALESCE(MAX(semester), 0) + 1 INTO v_next_semester
    FROM subjects
    WHERE student_id = p_student_id;

    -- Nếu chưa có môn học nào, mặc định kỳ 1
    IF v_next_semester = 0 THEN
        SET v_next_semester = 1;
    END IF;

    -- Lấy môn học đề xuất
    SELECT
        ss.subject_code,
        ss.subject_name,
        ss.credits,
        ss.semester,
        ss.subject_type,
        ss.prerequisite
    FROM subjects ss
    WHERE ss.student_id = p_student_id
      AND ss.semester = v_next_semester
      AND ss.status = 'CHƯA_HỌC'
    ORDER BY ss.subject_type DESC, ss.subject_code;

END$$

DELIMITER ;

-- Trigger tự động cập nhật updated_at
DELIMITER $$

CREATE TRIGGER trg_students_update
BEFORE UPDATE ON students
FOR EACH ROW
BEGIN
    SET NEW.updated_at = CURRENT_TIMESTAMP;
END$$

DELIMITER ;

-- ===========================================
-- VIEWS
-- ===========================================

-- View thống kê học tập sinh viên
CREATE VIEW vw_student_progress AS
SELECT
    s.id as student_id,
    s.student_code,
    s.full_name,
    s.major,
    s.course,
    s.current_semester,
    COUNT(sub.id) as total_subjects,
    SUM(CASE WHEN sub.status = 'ĐÃ_HỌC' THEN 1 ELSE 0 END) as completed_subjects,
    SUM(CASE WHEN sub.status = 'CHƯA_HỌC' AND sub.subject_type = 'BẮT_BUỘC' THEN 1 ELSE 0 END) as missing_required,
    SUM(CASE WHEN sub.status = 'CHƯA_HỌC' AND sub.subject_type = 'TỰ_CHỌN' THEN 1 ELSE 0 END) as missing_elective,
    SUM(sub.credits) as total_credits,
    SUM(CASE WHEN sub.status = 'ĐÃ_HỌC' THEN sub.credits ELSE 0 END) as completed_credits
FROM students s
LEFT JOIN subjects sub ON s.id = sub.student_id
GROUP BY s.id, s.student_code, s.full_name, s.major, s.course, s.current_semester;

-- View lịch học theo kỳ
CREATE VIEW vw_semester_schedule AS
SELECT
    academic_year,
    semester,
    subject_code,
    subject_name,
    schedule_group,
    max_students,
    COUNT(*) OVER (PARTITION BY semester) as subjects_in_semester
FROM semester_schedule
ORDER BY academic_year, semester, schedule_group;

-- ===========================================
-- KIỂM TRA DATABASE
-- ===========================================

-- Kiểm tra các bảng đã tạo
SHOW TABLES;

-- Kiểm tra cấu trúc bảng
DESCRIBE students;
DESCRIBE subjects;
DESCRIBE semester_schedule;
DESCRIBE chat_history;
DESCRIBE uploaded_files;

-- Kiểm tra dữ liệu mẫu
SELECT 'Sinh viên' as table_name, COUNT(*) as record_count FROM students
UNION ALL
SELECT 'Môn học', COUNT(*) FROM subjects
UNION ALL
SELECT 'Lịch học', COUNT(*) FROM semester_schedule
UNION ALL
SELECT 'Lịch sử chat', COUNT(*) FROM chat_history
UNION ALL
SELECT 'File upload', COUNT(*) FROM uploaded_files;

-- Test các hàm và procedure
SELECT
    student_code,
    full_name,
    fn_calculate_completed_credits(id) as completed_credits,
    fn_count_missing_subjects(id) as missing_subjects
FROM students;

-- Test procedure
CALL sp_get_student_progress(1);
CALL sp_get_recommended_subjects(1);

-- Test view
SELECT * FROM vw_student_progress LIMIT 5;
SELECT * FROM vw_semester_schedule WHERE semester = 3;

-- ===========================================
-- GRANT PERMISSIONS (Tùy chọn)
-- ===========================================
/*
-- Tạo user cho ứng dụng
CREATE USER 'chatbot_user'@'localhost' IDENTIFIED BY 'SecurePass123!';

-- Cấp quyền
GRANT SELECT, INSERT, UPDATE, DELETE ON student_chatbot.* TO 'chatbot_user'@'localhost';
GRANT EXECUTE ON PROCEDURE student_chatbot.* TO 'chatbot_user'@'localhost';
GRANT EXECUTE ON FUNCTION student_chatbot.* TO 'chatbot_user'@'localhost';

FLUSH PRIVILEGES;
*/

-- ===========================================
-- BACKUP COMMANDS (Tùy chọn)
-- ===========================================
/*
-- Backup toàn bộ database
-- mysqldump -u root -p student_chatbot > backup_student_chatbot_$(date +%Y%m%d).sql

-- Backup chỉ schema
-- mysqldump -u root -p --no-data student_chatbot > schema_student_chatbot.sql

-- Backup chỉ dữ liệu
-- mysqldump -u root -p --no-create-info student_chatbot > data_student_chatbot.sql
*/

-- ===========================================
-- RESET DATABASE (Nếu cần)
-- ===========================================
/*
-- Xóa toàn bộ database
-- DROP DATABASE IF EXISTS student_chatbot;

-- Tạo lại database
-- CREATE DATABASE student_chatbot;
-- USE student_chatbot;
-- SOURCE database_schema.sql;
*/

-- ===========================================
-- KẾT THÚC FILE
-- ===========================================
SELECT 'Database schema created successfully!' as message;