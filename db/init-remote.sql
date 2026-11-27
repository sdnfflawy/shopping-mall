-- 원격(가비아) 서버 MariaDB 에서 root 로 실행하는 초기화 스크립트 (최초 1회)
-- ※ 아래 두 군데를 실제 값으로 바꾼 뒤 실행하세요.
--    '접속허용IP'      : 백엔드가 접속해 오는 IP (개발 PC/사무실 공인 IP). 서버에서 앱을 돌린다면 localhost
--    '강력한비밀번호'  : 영문 대소문자+숫자+특수문자 12자 이상 권장 (Git에 올리지 마세요)
-- 테이블은 백엔드를 처음 실행하면 schema.sql 이 자동으로 만듭니다.

CREATE DATABASE IF NOT EXISTS shopdb DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

CREATE USER IF NOT EXISTS 'shop'@'접속허용IP' IDENTIFIED BY '강력한비밀번호';
GRANT ALL PRIVILEGES ON shopdb.* TO 'shop'@'접속허용IP';

-- 서버 안에서 직접 확인/작업할 때를 위해 (같은 서버 접속용)
CREATE USER IF NOT EXISTS 'shop'@'localhost' IDENTIFIED BY '강력한비밀번호';
GRANT ALL PRIVILEGES ON shopdb.* TO 'shop'@'localhost';

FLUSH PRIVILEGES;

-- 확인
SHOW GRANTS FOR 'shop'@'접속허용IP';