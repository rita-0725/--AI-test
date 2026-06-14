# 人才招聘系统 - 启动说明

## 前置要求
- JDK 21 (已安装)
- Maven 3.9.11 (已安装)
- MySQL 5.5.14 (已安装)
- Node.js 22.19.0 (已安装)

## 启动步骤

### 1. 创建MySQL数据库

打开命令行，执行以下SQL：

```bash
mysql -u root -p
```

然后执行：

```sql
CREATE DATABASE IF NOT EXISTS recruitment_db DEFAULT CHARACTER SET utf8 COLLATE utf8_general_ci;
USE recruitment_db;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    status INT NOT NULL DEFAULT 1,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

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

CREATE TABLE IF NOT EXISTS admins (
    id BIGINT PRIMARY KEY,
    real_name VARCHAR(50),
    email VARCHAR(100)
);

-- 插入默认管理员 (密码: admin123)
INSERT INTO users (username, password, role, status) VALUES 
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'ADMIN', 1);
INSERT INTO admins (id, real_name, email) VALUES 
(1, '系统管理员', 'admin@hr.com');

EXIT;
```

### 2. 启动后端

打开一个新的命令行窗口：

```bash
cd d:\Rita的college\大三下\软测\exp\exp\backend
mvn spring-boot:run
```

等待看到 "Started RecruitmentSystemApplication" 后，后端就启动成功了。

### 3. 启动前端

打开另一个命令行窗口：

```bash
cd d:\Rita的college\大三下\软测\exp\exp\frontend
npm install
npm run dev
```

### 4. 访问项目

- 前端地址: http://localhost:3000
- 后端API: http://localhost:8080
- Swagger文档: http://localhost:8080/swagger-ui.html

### 5. 登录测试

使用默认管理员账号登录：
- 用户名: admin
- 密码: admin123

---

## 生成在线链接（可选）

如果需要在线访问，可以使用内网穿透工具：

### 使用ngrok:

1. 下载ngrok: https://ngrok.com/download
2. 注册账号获取authtoken
3. 配置authtoken: `ngrok config add-authtoken <your-token>`
4. 启动穿透:
   ```bash
   ngrok http 3000
   ```
5. 复制生成的https链接即可访问

### 使用花生壳:
下载花生壳客户端，注册后添加内网穿透规则即可。
