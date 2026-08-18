-- PostgreSQL Database Build Script for Software Development Document Environment

DROP TABLE IF EXISTS sdm_audit_trail CASCADE;
DROP TABLE IF EXISTS sdm_approval_requests CASCADE;
DROP TABLE IF EXISTS sdm_documents CASCADE;
DROP TABLE IF EXISTS sdm_phase_deliverables CASCADE;
DROP TABLE IF EXISTS sdm_user_roles CASCADE;
DROP TABLE IF EXISTS sdm_users CASCADE;
DROP TABLE IF EXISTS sdm_system_configs CASCADE;

-- Users Table
CREATE TABLE sdm_users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    email VARCHAR(150),
    phone VARCHAR(50),
    locked BOOLEAN DEFAULT FALSE NOT NULL,
    expired BOOLEAN DEFAULT FALSE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL
);

-- User Roles Table
CREATE TABLE sdm_user_roles (
    user_id BIGINT NOT NULL REFERENCES sdm_users(id) ON DELETE CASCADE,
    role VARCHAR(50) NOT NULL,
    PRIMARY KEY (user_id, role)
);

-- Phase Deliverables Master Table
CREATE TABLE sdm_phase_deliverables (
    id BIGSERIAL PRIMARY KEY,
    phase_number INT NOT NULL,
    phase_name VARCHAR(100) NOT NULL,
    deliverable_code VARCHAR(20) NOT NULL UNIQUE,
    deliverable_title VARCHAR(255) NOT NULL,
    default_description TEXT
);

-- Documents Table
CREATE TABLE sdm_documents (
    id BIGSERIAL PRIMARY KEY,
    doc_id VARCHAR(20) NOT NULL UNIQUE,
    app_code VARCHAR(10) NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    phase_number INT NOT NULL,
    phase_name VARCHAR(100) NOT NULL,
    deliverable_code VARCHAR(20) NOT NULL,
    version_number VARCHAR(20) DEFAULT '1.0' NOT NULL,
    file_name VARCHAR(255),
    file_type VARCHAR(50),
    file_path VARCHAR(500),
    status VARCHAR(50) DEFAULT 'PROCESSED' NOT NULL,
    uploader_username VARCHAR(100) NOT NULL,
    approver_username VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL
);

-- Approval Requests Table
CREATE TABLE sdm_approval_requests (
    id BIGSERIAL PRIMARY KEY,
    doc_id VARCHAR(20) NOT NULL,
    app_code VARCHAR(10) NOT NULL,
    title VARCHAR(255) NOT NULL,
    version_number VARCHAR(20) NOT NULL,
    maker_username VARCHAR(100) NOT NULL,
    checker_username VARCHAR(100),
    status VARCHAR(50) DEFAULT 'PENDING' NOT NULL,
    comments TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    reviewed_at TIMESTAMP
);

-- Audit Trail Table
CREATE TABLE sdm_audit_trail (
    id BIGSERIAL PRIMARY KEY,
    doc_id VARCHAR(20),
    action_type VARCHAR(100) NOT NULL,
    performed_by VARCHAR(100) NOT NULL,
    details TEXT,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL
);

-- System Configs Table
CREATE TABLE sdm_system_configs (
    config_key VARCHAR(100) PRIMARY KEY,
    config_value VARCHAR(500) NOT NULL,
    description VARCHAR(255)
);

-- Seed Data
INSERT INTO sdm_users (username, password, full_name, email, phone, locked, expired)
VALUES ('admin', '$2a$10$e8R3N2Yk8aG7c03B7C/2s.D48O0O4e41n12vJ5gK0/X8yS0xO5q2O', 'System Administrator', 'admin@cth.com', '+1234567890', FALSE, FALSE);

INSERT INTO sdm_user_roles (user_id, role) VALUES (1, 'ROLE_ADMIN'), (1, 'ROLE_MAKER'), (1, 'ROLE_CHECKER');

INSERT INTO sdm_system_configs (config_key, config_value, description) VALUES ('APPLICATION_NAME', 'Software Development Document Environment', 'Configurable System Title');
INSERT INTO sdm_system_configs (config_key, config_value, description) VALUES ('DEFAULT_APP_CODE', 'SDM', '3-character default application code');
INSERT INTO sdm_system_configs (config_key, config_value, description) VALUES ('LDAP_ENABLED', 'false', 'Enable Windows AD LDAP authentication');
INSERT INTO sdm_system_configs (config_key, config_value, description) VALUES ('SMS_AUTH_ENABLED', 'false', 'Enable SMS 2FA notification');
INSERT INTO sdm_system_configs (config_key, config_value, description) VALUES ('EMAIL_AUTH_ENABLED', 'false', 'Enable Email 2FA notification');
INSERT INTO sdm_system_configs (config_key, config_value, description) VALUES ('APPROVER_NOTIFICATION_ENABLED', 'false', 'Notify approvers on document submission');
