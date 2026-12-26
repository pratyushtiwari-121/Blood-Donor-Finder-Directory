-- Blood Donor Finder Directory database
CREATE DATABASE IF NOT EXISTS blood_donor_db;
USE blood_donor_db;

CREATE TABLE IF NOT EXISTS donors (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    blood_group VARCHAR(5) NOT NULL,
    city VARCHAR(100) NOT NULL,
    contact VARCHAR(10) NOT NULL UNIQUE,
    age INT NOT NULL,
    available BOOLEAN NOT NULL DEFAULT TRUE
);

INSERT IGNORE INTO donors (name, blood_group, city, contact, age, available) VALUES
('Aarav Sharma', 'O+', 'Delhi', '9810011223', 26, TRUE),
('Priya Verma', 'O+', 'Delhi', '9810044556', 24, TRUE),
('Rohan Mehta', 'O+', 'Delhi', '9810077889', 31, FALSE),
('Ananya Iyer', 'A+', 'Mumbai', '9820011224', 29, TRUE),
('Vikram Singh', 'B+', 'Delhi', '9811122334', 35, TRUE),
('Sneha Patel', 'AB+', 'Ahmedabad', '9898011225', 27, TRUE),
('Karthik Nair', 'O-', 'Bengaluru', '9845011226', 30, TRUE),
('Neha Gupta', 'A-', 'Pune', '9822011227', 25, FALSE),
('Arjun Reddy', 'B-', 'Hyderabad', '9849011228', 33, TRUE),
('Divya Krishnan', 'AB-', 'Chennai', '9840011229', 28, TRUE),
('Siddharth Bose', 'A+', 'Kolkata', '9830011230', 38, TRUE),
('Meera Joshi', 'B+', 'Jaipur', '9829011231', 22, TRUE),
('Rahul Kapoor', 'O+', 'Mumbai', '9820099881', 40, TRUE),
('Pooja Deshmukh', 'A+', 'Delhi', '9810099882', 23, FALSE),
('Nikhil Rao', 'B+', 'Bengaluru', '9845099883', 34, TRUE);
