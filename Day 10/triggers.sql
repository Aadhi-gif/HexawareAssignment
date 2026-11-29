-- Set 3: Hospital Bed Capacity Control
-- MySQL 8.0 | Run this file first.

CREATE DATABASE IF NOT EXISTS hospital_bed_db;
USE hospital_bed_db;

-- Drop child tables before parent tables so the script can be rerun.
DROP TABLE IF EXISTS admission_audit;
DROP TABLE IF EXISTS admissions;
DROP TABLE IF EXISTS wards;

CREATE TABLE wards (
    ward_id INT PRIMARY KEY,
    ward_name VARCHAR(100) NOT NULL,
    capacity INT NOT NULL,
    CONSTRAINT chk_ward_capacity CHECK (capacity > 0)
) ENGINE = InnoDB;

CREATE TABLE admissions (
    admission_id INT PRIMARY KEY,
    patient_name VARCHAR(100) NOT NULL,
    ward_id INT NOT NULL,
    admission_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status ENUM('ADMITTED', 'DISCHARGED', 'CANCELLED')
        NOT NULL DEFAULT 'ADMITTED',
    CONSTRAINT fk_admission_ward
        FOREIGN KEY (ward_id) REFERENCES wards(ward_id)
) ENGINE = InnoDB;

CREATE TABLE admission_audit (
    audit_id INT AUTO_INCREMENT PRIMARY KEY,
    action_type VARCHAR(10) NOT NULL,
    admission_id INT NOT NULL,
    patient_name VARCHAR(100),
    ward_id INT,
    old_status VARCHAR(20),
    new_status VARCHAR(20),
    changed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE = InnoDB;

-- Sample data: Ward 1 has capacity 2 and one occupied bed.
INSERT INTO wards (ward_id, ward_name, capacity) VALUES
(1, 'General Ward', 2),
(2, 'ICU', 3);

INSERT INTO admissions
    (admission_id, patient_name, ward_id, admission_date, status)
VALUES
(1001, 'Arun', 1, '2026-11-20 09:00:00', 'ADMITTED'),
(2001, 'Meena', 2, '2026-11-20 10:00:00', 'ADMITTED');

DELIMITER //

-- Task 1: Stop an admission when the ward is already full.
CREATE TRIGGER trg_admissions_before_insert_capacity
BEFORE INSERT ON admissions
FOR EACH ROW
BEGIN
    DECLARE occupied_beds INT DEFAULT 0;

    IF NEW.status = 'ADMITTED' THEN
        SELECT COUNT(*)
        INTO occupied_beds
        FROM admissions
        WHERE ward_id = NEW.ward_id
          AND status = 'ADMITTED';

        IF occupied_beds >= (
            SELECT capacity
            FROM wards
            WHERE ward_id = NEW.ward_id
        ) THEN
            SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Admission rejected: ward bed capacity is full.';
        END IF;
    END IF;
END //

-- Task 2: Record every successful INSERT.
CREATE TRIGGER trg_admissions_after_insert_audit
AFTER INSERT ON admissions
FOR EACH ROW
BEGIN
    INSERT INTO admission_audit
        (action_type, admission_id, patient_name, ward_id,
         old_status, new_status)
    VALUES
        ('INSERT', NEW.admission_id, NEW.patient_name, NEW.ward_id,
         NULL, NEW.status);
END //

-- Task 2: Record every successful UPDATE, including old and new values.
CREATE TRIGGER trg_admissions_after_update_audit
AFTER UPDATE ON admissions
FOR EACH ROW
BEGIN
    INSERT INTO admission_audit
        (action_type, admission_id, patient_name, ward_id,
         old_status, new_status)
    VALUES
        ('UPDATE', NEW.admission_id, NEW.patient_name, NEW.ward_id,
         OLD.status, NEW.status);
END //

-- Task 2: Record every successful DELETE using the OLD row values.
CREATE TRIGGER trg_admissions_after_delete_audit
AFTER DELETE ON admissions
FOR EACH ROW
BEGIN
    INSERT INTO admission_audit
        (action_type, admission_id, patient_name, ward_id,
         old_status, new_status)
    VALUES
        ('DELETE', OLD.admission_id, OLD.patient_name, OLD.ward_id,
         OLD.status, NULL);
END //

DELIMITER ;

-- Verify the initial setup.
SELECT * FROM wards ORDER BY ward_id;
SELECT * FROM admissions ORDER BY admission_id;
