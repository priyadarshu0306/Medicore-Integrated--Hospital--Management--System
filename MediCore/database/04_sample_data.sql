-- MediCore: sample data. Safe to re-run: it only inserts rows that do not already exist.
USE medicore;

-- Admin login: username = admin , password = admin123  (SHA-256 hash stored)
INSERT INTO users (username, password_hash, role)
SELECT 'admin', SHA2('admin123', 256), 'ADMIN'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'admin');

INSERT INTO doctors (name, specialization, phone, email, consultation_fee)
SELECT 'Dr. Ramesh Kumar', 'Cardiology', '9876500001', 'ramesh@medicore.com', 800.00
WHERE NOT EXISTS (SELECT 1 FROM doctors WHERE phone = '9876500001');
INSERT INTO doctors (name, specialization, phone, email, consultation_fee)
SELECT 'Dr. Priya Sharma', 'Pediatrics', '9876500002', 'priya@medicore.com', 600.00
WHERE NOT EXISTS (SELECT 1 FROM doctors WHERE phone = '9876500002');
INSERT INTO doctors (name, specialization, phone, email, consultation_fee)
SELECT 'Dr. Arun Vijay', 'Orthopedics', '9876500003', 'arun@medicore.com', 700.00
WHERE NOT EXISTS (SELECT 1 FROM doctors WHERE phone = '9876500003');

INSERT INTO patients (name, age, gender, phone, address)
SELECT 'Suresh Babu', 45, 'Male', '9123400001', 'Anna Nagar, Chennai'
WHERE NOT EXISTS (SELECT 1 FROM patients WHERE phone = '9123400001');
INSERT INTO patients (name, age, gender, phone, address)
SELECT 'Lakshmi Devi', 32, 'Female', '9123400002', 'T Nagar, Chennai'
WHERE NOT EXISTS (SELECT 1 FROM patients WHERE phone = '9123400002');
INSERT INTO patients (name, age, gender, phone, address)
SELECT 'Karthik Raja', 8, 'Male', '9123400003', 'Velachery, Chennai'
WHERE NOT EXISTS (SELECT 1 FROM patients WHERE phone = '9123400003');
