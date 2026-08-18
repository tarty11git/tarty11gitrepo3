-- Microsoft SQL Server Build Script for Software Development Document Environment

IF OBJECT_ID('dbo.sdm_audit_trail', 'U') IS NOT NULL DROP TABLE dbo.sdm_audit_trail;
IF OBJECT_ID('dbo.sdm_approval_requests', 'U') IS NOT NULL DROP TABLE dbo.sdm_approval_requests;
IF OBJECT_ID('dbo.sdm_documents', 'U') IS NOT NULL DROP TABLE dbo.sdm_documents;
IF OBJECT_ID('dbo.sdm_phase_deliverables', 'U') IS NOT NULL DROP TABLE dbo.sdm_phase_deliverables;
IF OBJECT_ID('dbo.sdm_user_roles', 'U') IS NOT NULL DROP TABLE dbo.sdm_user_roles;
IF OBJECT_ID('dbo.sdm_users', 'U') IS NOT NULL DROP TABLE dbo.sdm_users;
IF OBJECT_ID('dbo.sdm_system_configs', 'U') IS NOT NULL DROP TABLE dbo.sdm_system_configs;

-- Users Table
CREATE TABLE dbo.sdm_users (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    username NVARCHAR(100) NOT NULL UNIQUE,
    password NVARCHAR(255) NOT NULL,
    full_name NVARCHAR(150) NOT NULL,
    email NVARCHAR(150),
    phone NVARCHAR(50),
    locked BIT DEFAULT 0 NOT NULL,
    expired BIT DEFAULT 0 NOT NULL,
    created_at DATETIME2 DEFAULT GETDATE() NOT NULL
);

-- User Roles Table
CREATE TABLE dbo.sdm_user_roles (
    user_id BIGINT NOT NULL,
    role NVARCHAR(50) NOT NULL,
    CONSTRAINT PK_sdm_user_roles PRIMARY KEY (user_id, role),
    CONSTRAINT FK_sdm_user_roles_users FOREIGN KEY (user_id) REFERENCES dbo.sdm_users(id) ON DELETE CASCADE
);

-- Phase Deliverables Master Table
CREATE TABLE dbo.sdm_phase_deliverables (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    phase_number INT NOT NULL,
    phase_name NVARCHAR(100) NOT NULL,
    deliverable_code NVARCHAR(20) NOT NULL UNIQUE,
    deliverable_title NVARCHAR(255) NOT NULL,
    default_description NVARCHAR(1000)
);

-- Documents Table
CREATE TABLE dbo.sdm_documents (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    doc_id NVARCHAR(20) NOT NULL UNIQUE,
    app_code NVARCHAR(10) NOT NULL,
    title NVARCHAR(255) NOT NULL,
    description NVARCHAR(1000),
    phase_number INT NOT NULL,
    phase_name NVARCHAR(100) NOT NULL,
    deliverable_code NVARCHAR(20) NOT NULL,
    version_number NVARCHAR(20) DEFAULT '1.0' NOT NULL,
    file_name NVARCHAR(255),
    file_type NVARCHAR(50),
    file_path NVARCHAR(500),
    status NVARCHAR(50) DEFAULT 'PROCESSED' NOT NULL,
    uploader_username NVARCHAR(100) NOT NULL,
    approver_username NVARCHAR(100),
    created_at DATETIME2 DEFAULT GETDATE() NOT NULL,
    updated_at DATETIME2 DEFAULT GETDATE() NOT NULL
);

-- Approval Requests Table
CREATE TABLE dbo.sdm_approval_requests (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    doc_id NVARCHAR(20) NOT NULL,
    app_code NVARCHAR(10) NOT NULL,
    title NVARCHAR(255) NOT NULL,
    version_number NVARCHAR(20) NOT NULL,
    maker_username NVARCHAR(100) NOT NULL,
    checker_username NVARCHAR(100),
    status NVARCHAR(50) DEFAULT 'PENDING' NOT NULL,
    comments NVARCHAR(1000),
    created_at DATETIME2 DEFAULT GETDATE() NOT NULL,
    reviewed_at DATETIME2
);

-- Audit Trail Table
CREATE TABLE dbo.sdm_audit_trail (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    doc_id NVARCHAR(20),
    action_type NVARCHAR(100) NOT NULL,
    performed_by NVARCHAR(100) NOT NULL,
    details NVARCHAR(1000),
    timestamp DATETIME2 DEFAULT GETDATE() NOT NULL
);

-- System Configs Table
CREATE TABLE dbo.sdm_system_configs (
    config_key NVARCHAR(100) PRIMARY KEY,
    config_value NVARCHAR(500) NOT NULL,
    description NVARCHAR(255)
);

-- Seed Data
INSERT INTO dbo.sdm_users (username, password, full_name, email, phone, locked, expired)
VALUES ('admin', '$2a$10$e8R3N2Yk8aG7c03B7C/2s.D48O0O4e41n12vJ5gK0/X8yS0xO5q2O', 'System Administrator', 'admin@cth.com', '+1234567890', 0, 0);

INSERT INTO dbo.sdm_user_roles (user_id, role) VALUES (1, 'ROLE_ADMIN');
INSERT INTO dbo.sdm_user_roles (user_id, role) VALUES (1, 'ROLE_MAKER');
INSERT INTO dbo.sdm_user_roles (user_id, role) VALUES (1, 'ROLE_CHECKER');

INSERT INTO dbo.sdm_system_configs (config_key, config_value, description) VALUES ('APPLICATION_NAME', 'Software Development Document Environment', 'Configurable System Title');
INSERT INTO dbo.sdm_system_configs (config_key, config_value, description) VALUES ('DEFAULT_APP_CODE', 'SDM', '3-character default application code');
INSERT INTO dbo.sdm_system_configs (config_key, config_value, description) VALUES ('LDAP_ENABLED', 'false', 'Enable Windows AD LDAP authentication');
INSERT INTO dbo.sdm_system_configs (config_key, config_value, description) VALUES ('SMS_AUTH_ENABLED', 'false', 'Enable SMS 2FA notification');
INSERT INTO dbo.sdm_system_configs (config_key, config_value, description) VALUES ('EMAIL_AUTH_ENABLED', 'false', 'Enable Email 2FA notification');
INSERT INTO dbo.sdm_system_configs (config_key, config_value, description) VALUES ('APPROVER_NOTIFICATION_ENABLED', 'false', 'Notify approvers on document submission');
