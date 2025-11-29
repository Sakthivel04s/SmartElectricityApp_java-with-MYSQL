CREATE DATABASE EB_Database;
USE EB_Database;

-- Consumer table 
CREATE TABLE consumers (
    consumer_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50),
    location VARCHAR(50)
);

-- Monthly consumption table
CREATE TABLE consumption (
    id INT AUTO_INCREMENT PRIMARY KEY,
    consumer_id INT,
    month_name VARCHAR(20),
    units INT,
    FOREIGN KEY (consumer_id) REFERENCES consumers(consumer_id)
);

INSERT INTO consumers(name, location) VALUES
('Arun', 'Chennai'),
('Priya', 'Coimbatore'),
('Kumar', 'Madurai');

INSERT INTO consumption (consumer_id, month_name, units) VALUES
(1, 'May', 210),
(1, 'Jun', 250),
(1, 'Jul', 270),
(1, 'Aug', 290),
(1, 'Sep', 310),
(1, 'Oct', 330),
(2, 'May', 210),
(2, 'Jun', 250),
(2, 'Jul', 270),
(2, 'Aug', 290),
(3, 'Sep', 310),
(3, 'Oct', 330);

select*from consumers;
select*from consumption;