-- MariaDB lab 계정 생성 Script (root 계정으로 실행)
CREATE DATABASE IF NOT EXISTS lab_db;

CREATE USER IF NOT EXISTS 'lab'@'%' IDENTIFIED BY 'lab';
GRANT ALL PRIVILEGES ON lab_db.* TO 'lab'@'%';
FLUSH PRIVILEGES;
