CREATE DATABASE IF NOT EXISTS customer_management;
USE customer_management;

CREATE TABLE IF NOT EXISTS countries (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    CONSTRAINT uk_country_name UNIQUE (name)
);

CREATE TABLE IF NOT EXISTS cities (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    CONSTRAINT uk_city_name UNIQUE (name)
);

CREATE TABLE IF NOT EXISTS customers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    date_of_birth DATE NOT NULL,
    nic_number VARCHAR(50) NOT NULL,
    CONSTRAINT uk_customer_nic UNIQUE (nic_number)
);

CREATE TABLE IF NOT EXISTS customer_mobiles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    mobile_number VARCHAR(30) NOT NULL,
    customer_id BIGINT NOT NULL,
    CONSTRAINT fk_mobile_customer FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS customer_addresses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    address_line_1 VARCHAR(200) NOT NULL,
    address_line_2 VARCHAR(200),
    city_id BIGINT NOT NULL,
    country_id BIGINT NOT NULL,
    customer_id BIGINT NOT NULL,
    CONSTRAINT fk_address_city FOREIGN KEY (city_id) REFERENCES cities(id),
    CONSTRAINT fk_address_country FOREIGN KEY (country_id) REFERENCES countries(id),
    CONSTRAINT fk_address_customer FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS customer_family_relations (
    customer_id BIGINT NOT NULL,
    family_member_id BIGINT NOT NULL,
    PRIMARY KEY (customer_id, family_member_id),
    CONSTRAINT fk_family_customer FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE,
    CONSTRAINT fk_family_member FOREIGN KEY (family_member_id) REFERENCES customers(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS bulk_import_jobs (
    id VARCHAR(64) PRIMARY KEY,
    status VARCHAR(20) NOT NULL,
    total_records BIGINT NOT NULL DEFAULT 0,
    created_records BIGINT NOT NULL DEFAULT 0,
    updated_records BIGINT NOT NULL DEFAULT 0,
    failed_records BIGINT NOT NULL DEFAULT 0,
    error_message VARCHAR(1000),
    created_at DATETIME NOT NULL,
    completed_at DATETIME NULL
);

CREATE INDEX idx_customer_nic ON customers(nic_number);
CREATE INDEX idx_mobile_customer ON customer_mobiles(customer_id);
CREATE INDEX idx_address_customer ON customer_addresses(customer_id);
CREATE INDEX idx_family_customer ON customer_family_relations(customer_id);
CREATE INDEX idx_family_member ON customer_family_relations(family_member_id);
