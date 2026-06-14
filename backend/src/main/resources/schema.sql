-- 人才招聘系统数据库初始化脚本
-- 创建数据库
CREATE DATABASE IF NOT EXISTS recruitment_db DEFAULT CHARACTER SET utf8 COLLATE utf8_general_ci;

USE recruitment_db;

-- 用户基础表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    user_type VARCHAR(20) NOT NULL,
    status INT NOT NULL DEFAULT 1,
    created_at DATETIME,
    updated_at DATETIME
);

-- 个人用户表
CREATE TABLE IF NOT EXISTS personal_users (
    id BIGINT PRIMARY KEY,
    real_name VARCHAR(50),
    phone VARCHAR(20),
    email VARCHAR(100),
    gender VARCHAR(10),
    education VARCHAR(50),
    address VARCHAR(100),
    introduction TEXT
);

-- 企业用户表
CREATE TABLE IF NOT EXISTS enterprises (
    id BIGINT PRIMARY KEY,
    company_name VARCHAR(100) NOT NULL,
    contact_person VARCHAR(50),
    contact_phone VARCHAR(20),
    email VARCHAR(100),
    address VARCHAR(200),
    description TEXT,
    industry VARCHAR(100),
    scale VARCHAR(50),
    business_license VARCHAR(100),
    verified INT NOT NULL DEFAULT 0
);

-- 管理员表
CREATE TABLE IF NOT EXISTS admins (
    id BIGINT PRIMARY KEY,
    real_name VARCHAR(50),
    email VARCHAR(100)
);

-- 职位表
CREATE TABLE IF NOT EXISTS jobs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    enterprise_id BIGINT NOT NULL,
    category VARCHAR(50),
    location VARCHAR(100),
    salary_min DECIMAL(10,2),
    salary_max DECIMAL(10,2),
    education VARCHAR(50),
    experience VARCHAR(50),
    description TEXT,
    requirements TEXT,
    job_type VARCHAR(50),
    status INT NOT NULL DEFAULT 1,
    created_at DATETIME,
    updated_at DATETIME,
    FOREIGN KEY (enterprise_id) REFERENCES enterprises(id)
);

-- 简历表
CREATE TABLE IF NOT EXISTS resumes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(100),
    real_name VARCHAR(50),
    phone VARCHAR(20),
    email VARCHAR(100),
    gender VARCHAR(10),
    education VARCHAR(50),
    school VARCHAR(100),
    major VARCHAR(50),
    address VARCHAR(100),
    work_experience TEXT,
    project_experience TEXT,
    skills TEXT,
    self_introduction TEXT,
    is_default INT NOT NULL DEFAULT 0,
    created_at DATETIME,
    updated_at DATETIME,
    FOREIGN KEY (user_id) REFERENCES personal_users(id)
);

-- 求职申请表
CREATE TABLE IF NOT EXISTS job_applications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    job_id BIGINT NOT NULL,
    resume_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    enterprise_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    cover_letter TEXT,
    reply TEXT,
    created_at DATETIME,
    updated_at DATETIME,
    FOREIGN KEY (job_id) REFERENCES jobs(id),
    FOREIGN KEY (resume_id) REFERENCES resumes(id),
    FOREIGN KEY (user_id) REFERENCES personal_users(id),
    FOREIGN KEY (enterprise_id) REFERENCES enterprises(id)
);

-- 留言表
CREATE TABLE IF NOT EXISTS messages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    content TEXT NOT NULL,
    name VARCHAR(50),
    email VARCHAR(100),
    phone VARCHAR(20),
    user_id BIGINT,
    status VARCHAR(20) NOT NULL DEFAULT 'UNREAD',
    reply TEXT,
    created_at DATETIME,
    updated_at DATETIME,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- 插入默认管理员账号（密码：admin123）
DELETE FROM admins WHERE id = 1;
DELETE FROM users WHERE username = 'admin';
INSERT INTO users (username, password, role, user_type, status) VALUES 
('admin', '$2a$10$/p6hIktQPyAHUNybVy7evupUgkkEvibfbQY7aFNWAGuSoLHLJnhL6', 'ADMIN', 'ADMIN', 1);
INSERT INTO admins (id, real_name, email) VALUES 
(1, '系统管理员', 'admin@hr.com');

-- ==================== 测试数据 ====================

-- 插入测试个人用户（密码：user123）
DELETE FROM personal_users WHERE id IN (2, 3);
DELETE FROM users WHERE username IN ('user1', 'user2');
INSERT INTO users (username, password, role, user_type, status) VALUES 
('user1', '$2a$10$/p6hIktQPyAHUNybVy7evupUgkkEvibfbQY7aFNWAGuSoLHLJnhL6', 'PERSONAL', 'PERSONAL', 1),
('user2', '$2a$10$/p6hIktQPyAHUNybVy7evupUgkkEvibfbQY7aFNWAGuSoLHLJnhL6', 'PERSONAL', 'PERSONAL', 1);

-- 插入个人用户详情
INSERT IGNORE INTO personal_users (id, real_name, phone, email, gender, education, address, introduction) VALUES 
(2, '张三', '13800138001', 'zhangsan@example.com', '男', '本科', '北京市朝阳区', '5年Java开发经验，熟悉Spring Boot框架'),
(3, '李四', '13800138002', 'lisi@example.com', '女', '硕士', '上海市浦东新区', '3年前端开发经验，精通Vue.js');

-- 插入测试企业用户（密码：enterprise123）
DELETE FROM enterprises WHERE id IN (4, 5);
DELETE FROM users WHERE username IN ('enterprise1', 'enterprise2');
INSERT INTO users (username, password, role, user_type, status) VALUES 
('enterprise1', '$2a$10$/p6hIktQPyAHUNybVy7evupUgkkEvibfbQY7aFNWAGuSoLHLJnhL6', 'ENTERPRISE', 'ENTERPRISE', 1),
('enterprise2', '$2a$10$/p6hIktQPyAHUNybVy7evupUgkkEvibfbQY7aFNWAGuSoLHLJnhL6', 'ENTERPRISE', 'ENTERPRISE', 1);

-- 插入企业用户详情
INSERT IGNORE INTO enterprises (id, company_name, contact_person, contact_phone, email, address, description, industry, scale, business_license, verified) VALUES 
(4, '北京科技有限公司', '王经理', '13800138004', 'contact@beijing-tech.com', '北京市海淀区中关村', '专注于软件开发和技术咨询服务', '互联网', '100-500人', 'BJ2024001', 1),
(5, '上海创新科技', '李总监', '13800138005', 'hr@shanghai-innov.com', '上海市静安区', '提供企业数字化转型解决方案', '金融科技', '50-100人', 'SH2024002', 1);

-- 插入测试职位
INSERT IGNORE INTO jobs (title, enterprise_id, category, location, salary_min, salary_max, education, experience, description, requirements, job_type, status) VALUES 
('Java高级开发工程师', 4, '技术开发', '北京', 15000, 25000, '本科', '3-5年', '负责公司核心系统开发', '熟悉Java、Spring Boot、MySQL', '全职', 1),
('前端开发工程师', 4, '技术开发', '北京', 12000, 20000, '本科', '2-3年', '负责公司官网和后台管理系统开发', '熟悉Vue.js、React', '全职', 1),
('产品经理', 5, '产品', '上海', 18000, 30000, '本科', '3-5年', '负责产品规划和需求分析', '有互联网产品经验优先', '全职', 1),
('UI设计师', 5, '设计', '上海', 10000, 18000, '大专', '2-3年', '负责产品界面设计', '熟悉Figma、Sketch', '全职', 1);

-- 插入测试简历
INSERT IGNORE INTO resumes (user_id, title, real_name, phone, email, gender, education, school, major, address, work_experience, skills, self_introduction, is_default) VALUES 
(2, 'Java开发工程师简历', '张三', '13800138001', 'zhangsan@example.com', '男', '本科', '北京大学', '计算机科学', '北京市朝阳区', '2019-2024 某科技公司 Java开发工程师', 'Java, Spring Boot, MySQL, Redis', '5年Java开发经验，热爱技术', 1),
(3, '前端开发工程师简历', '李四', '13800138002', 'lisi@example.com', '女', '硕士', '上海交通大学', '软件工程', '上海市浦东新区', '2021-2024 某互联网公司 前端开发', 'Vue.js, React, TypeScript', '3年前端开发经验，注重用户体验', 1);

-- 插入测试留言
INSERT IGNORE INTO messages (title, content, name, email, phone, status) VALUES 
('咨询招聘流程', '您好，想咨询一下招聘流程是怎样的？', '匿名用户', 'guest@example.com', '13800138000', 'UNREAD'),
('建议反馈', '建议增加职位搜索功能', '匿名用户', 'feedback@example.com', '', 'UNREAD');
