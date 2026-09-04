CREATE TABLE IF NOT EXISTS users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  phone VARCHAR(20),
  role VARCHAR(20) DEFAULT 'USER',
  status INT DEFAULT 1,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS equipment (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  description VARCHAR(500),
  fee DECIMAL(10,2) DEFAULT 0,
  total_quantity INT DEFAULT 0,
  lab_name VARCHAR(100),
  model VARCHAR(100),
  status_desc VARCHAR(50),
  status INT DEFAULT 1,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS reservations (
  id INT AUTO_INCREMENT PRIMARY KEY,
  reservation_no VARCHAR(50) NOT NULL UNIQUE,
  user_id INT,
  equipment_id INT,
  quantity INT,
  total_fee DECIMAL(10,2),
  status VARCHAR(20) DEFAULT 'PENDING',
  applicant_name VARCHAR(100),
  applicant_phone VARCHAR(20),
  purpose VARCHAR(255),
  start_time TIMESTAMP,
  end_time TIMESTAMP,
  approver_id INT,
  approve_time TIMESTAMP,
  reject_reason VARCHAR(255),
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
