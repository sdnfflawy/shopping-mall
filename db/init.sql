-- 최초 1회만 실행합니다. (MariaDB에 root 또는 관리자 계정으로 접속해서 실행)
-- 테이블은 백엔드를 처음 실행하면 자동으로 만들어집니다.
CREATE DATABASE IF NOT EXISTS shopdb DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
CREATE USER IF NOT EXISTS 'shop'@'localhost' IDENTIFIED BY 'shop1234';
CREATE USER IF NOT EXISTS 'shop'@'127.0.0.1' IDENTIFIED BY 'shop1234';
GRANT ALL PRIVILEGES ON shopdb.* TO 'shop'@'localhost';
GRANT ALL PRIVILEGES ON shopdb.* TO 'shop'@'127.0.0.1';
FLUSH PRIVILEGES;