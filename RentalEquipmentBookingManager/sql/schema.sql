CREATE DATABASE IF NOT EXISTS rental_db;
USE rental_db;

CREATE TABLE IF NOT EXISTS equipment (
  equipment_id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  daily_charge DECIMAL(10,2) NOT NULL,
  total_quantity INT NOT NULL,
  equipment_condition ENUM('GOOD','FAIR','UNDER_REPAIR','DAMAGED') NOT NULL DEFAULT 'GOOD'
);

CREATE TABLE IF NOT EXISTS customer (
  customer_id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  phone VARCHAR(20),
  email VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS rental (
  rental_id INT AUTO_INCREMENT PRIMARY KEY,
  customer_id INT NOT NULL,
  equipment_id INT NOT NULL,
  quantity INT NOT NULL,
  start_date DATE NOT NULL,
  due_date DATE NOT NULL,
  return_date DATE NULL,
  status ENUM('ACTIVE','RETURNED') NOT NULL DEFAULT 'ACTIVE',
  rental_charge DECIMAL(10,2) NOT NULL DEFAULT 0,
  late_penalty DECIMAL(10,2) NOT NULL DEFAULT 0,
  FOREIGN KEY (customer_id) REFERENCES customer(customer_id),
  FOREIGN KEY (equipment_id) REFERENCES equipment(equipment_id)
);

INSERT INTO equipment(name,daily_charge,total_quantity,equipment_condition) VALUES
 ('Cement Mixer',800.00,3,'GOOD'),
 ('Power Drill',250.00,10,'GOOD'),
 ('Scaffolding Set',600.00,5,'FAIR'),
 ('Generator 5kVA',1500.00,2,'GOOD');
INSERT INTO customer(name,phone,email) VALUES
 ('Amit Sharma','9876543210','amit@example.com'),
 ('Neha Singh','9123456780','neha@example.com');
