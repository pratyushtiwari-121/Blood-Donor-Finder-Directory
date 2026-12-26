-- Blood Donor Finder Directory database
-- No sample dataset: donor records are added only through the registration form.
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
