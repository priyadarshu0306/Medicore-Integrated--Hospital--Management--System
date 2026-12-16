-- MediCore: SAFE table creation. Uses IF NOT EXISTS so existing tables/data are untouched.
USE medicore;

CREATE TABLE IF NOT EXISTS users (
    user_id       INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash CHAR(64)     NOT NULL,          -- SHA-256 hash (never plain text)
    role          VARCHAR(20)  NOT NULL DEFAULT 'ADMIN'
);

CREATE TABLE IF NOT EXISTS patients (
    patient_id INT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(100) NOT NULL,
    age        INT          NOT NULL,
    gender     VARCHAR(10)  NOT NULL,
    phone      VARCHAR(15)  NOT NULL,
    address    VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS doctors (
    doctor_id        INT AUTO_INCREMENT PRIMARY KEY,
    name             VARCHAR(100) NOT NULL,
    specialization   VARCHAR(100) NOT NULL,
    phone            VARCHAR(15)  NOT NULL,
    email            VARCHAR(100),
    consultation_fee DECIMAL(10,2) NOT NULL DEFAULT 500.00
);

CREATE TABLE IF NOT EXISTS appointments (
    appointment_id   INT AUTO_INCREMENT PRIMARY KEY,
    patient_id       INT NOT NULL,
    doctor_id        INT NOT NULL,
    appointment_date DATE NOT NULL,
    time_slot        VARCHAR(20) NOT NULL,
    status           VARCHAR(15) NOT NULL DEFAULT 'BOOKED',   -- BOOKED / CANCELLED
    FOREIGN KEY (patient_id) REFERENCES patients(patient_id),
    FOREIGN KEY (doctor_id)  REFERENCES doctors(doctor_id)
);

CREATE TABLE IF NOT EXISTS medical_records (
    record_id  INT AUTO_INCREMENT PRIMARY KEY,
    patient_id INT NOT NULL,
    doctor_id  INT NOT NULL,
    diagnosis  VARCHAR(255) NOT NULL,
    notes      VARCHAR(500),
    visit_date DATE NOT NULL,
    FOREIGN KEY (patient_id) REFERENCES patients(patient_id),
    FOREIGN KEY (doctor_id)  REFERENCES doctors(doctor_id)
);

CREATE TABLE IF NOT EXISTS prescriptions (
    prescription_id INT AUTO_INCREMENT PRIMARY KEY,
    record_id       INT NOT NULL,
    medicine_name   VARCHAR(100) NOT NULL,
    dosage          VARCHAR(50)  NOT NULL,
    duration        VARCHAR(50)  NOT NULL,
    FOREIGN KEY (record_id) REFERENCES medical_records(record_id)
);

CREATE TABLE IF NOT EXISTS bills (
    bill_id             INT AUTO_INCREMENT PRIMARY KEY,
    patient_id          INT NOT NULL,
    appointment_id      INT NULL,
    consultation_charge DECIMAL(10,2) NOT NULL,
    other_charges       DECIMAL(10,2) NOT NULL DEFAULT 0,
    total_amount        DECIMAL(10,2) NOT NULL,
    payment_method      VARCHAR(20) NOT NULL,          -- CASH / CARD / UPI
    payment_status      VARCHAR(10) NOT NULL,          -- PAID / PENDING
    bill_date           TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (patient_id)     REFERENCES patients(patient_id),
    FOREIGN KEY (appointment_id) REFERENCES appointments(appointment_id)
);
