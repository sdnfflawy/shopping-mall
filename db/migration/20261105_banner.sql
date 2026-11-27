-- 20261105_banner.sql : 메인 배너 관리 기능 추가 (v2)
-- ※ 백엔드를 재시작하면 schema.sql 이 같은 내용을 자동으로 실행하므로, 보통은 직접 실행할 필요가 없습니다.
--    (자동 실행이 꺼져 있는 서버(SQL_INIT_MODE=never)에서만 아래를 직접 실행하세요)

CREATE TABLE IF NOT EXISTS SHOP_BANNER (
    banner_id  BIGINT       NOT NULL AUTO_INCREMENT,
    image_path VARCHAR(300) NOT NULL,
    title      VARCHAR(100) NULL,
    link_url   VARCHAR(300) NULL,
    sort_no    INT          NOT NULL DEFAULT 0,
    active_yn  CHAR(1)      NOT NULL DEFAULT 'Y',
    reg_dt     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (banner_id),
    KEY idx_banner_sort (active_yn, sort_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS SHOP_SETTING (
    setting_key   VARCHAR(50)  NOT NULL,
    setting_value VARCHAR(200) NOT NULL,
    PRIMARY KEY (setting_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
