-- 쇼핑몰 스키마 (MariaDB). 기동할 때마다 실행되므로 모두 IF NOT EXISTS 입니다.

CREATE TABLE IF NOT EXISTS SHOP_MEMBER (
    member_id   VARCHAR(50)  NOT NULL COMMENT '로그인ID (가입 후 변경 불가, 탈퇴해도 삭제하지 않음)',
    password    VARCHAR(100) NOT NULL COMMENT 'BCrypt',
    name        VARCHAR(50)  NOT NULL,
    carrier     CHAR(2)      NULL COMMENT '통신사 01 SKT/02 KT/03 LGT/04 SKT알뜰/05 KT알뜰/06 LGT알뜰',
    phone       VARCHAR(20)  NULL,
    email       VARCHAR(100) NULL COMMENT '선택 입력',
    zip         VARCHAR(10)  NULL,
    addr        VARCHAR(200) NULL,
    addr_detail VARCHAR(200) NULL,
    refund_bank    VARCHAR(30) NULL COMMENT '환불계좌 은행 (가입 시 선택 안 함, 내정보수정에서 입력)',
    refund_account VARCHAR(30) NULL COMMENT '환불계좌 번호',
    refund_holder  VARCHAR(50) NULL COMMENT '환불계좌 예금주',
    role        VARCHAR(10)  NOT NULL DEFAULT 'USER'   COMMENT 'USER / ADMIN',
    status      VARCHAR(10)  NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE / WITHDRAWN',
    reg_dt      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    upd_dt      DATETIME     NULL,
    withdraw_dt DATETIME     NULL,
    PRIMARY KEY (member_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='회원';

CREATE TABLE IF NOT EXISTS SHOP_PRODUCT (
    product_id     BIGINT       NOT NULL AUTO_INCREMENT,
    product_code   VARCHAR(20)  NULL COMMENT 'M000000A 형식, 등록 직후 자동 부여',
    name           VARCHAR(200) NOT NULL,
    consumer_price BIGINT       NOT NULL DEFAULT 0 COMMENT '소비자가',
    price          BIGINT       NOT NULL DEFAULT 0 COMMENT '판매가',
    status         VARCHAR(10)  NOT NULL DEFAULT 'ON' COMMENT 'ON 판매함 / SOLDOUT 판매안함(품절) / HIDDEN 진열안함',
    image_path     VARCHAR(300) NULL,
    description    MEDIUMTEXT   NULL COMMENT '상세설명(HTML)',
    reg_dt         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    upd_dt         DATETIME     NULL,
    PRIMARY KEY (product_id),
    UNIQUE KEY uk_product_code (product_code),
    KEY idx_product_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='상품';

CREATE TABLE IF NOT EXISTS SHOP_CART (
    cart_id    BIGINT      NOT NULL AUTO_INCREMENT,
    member_id  VARCHAR(50) NOT NULL,
    product_id BIGINT      NOT NULL,
    qty        INT         NOT NULL DEFAULT 1,
    reg_dt     DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (cart_id),
    UNIQUE KEY uk_cart (member_id, product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='장바구니';

CREATE TABLE IF NOT EXISTS SHOP_ORDER_SEQ (
    seq_date CHAR(8) NOT NULL COMMENT 'yyyyMMdd',
    seq      INT     NOT NULL DEFAULT 0,
    PRIMARY KEY (seq_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='주문번호 일련번호(하루 단위)';

CREATE TABLE IF NOT EXISTS SHOP_ORDER (
    order_id       BIGINT       NOT NULL AUTO_INCREMENT,
    order_no       VARCHAR(20)  NOT NULL COMMENT 'yyyyMMdd-0000001',
    member_id      VARCHAR(50)  NOT NULL,
    buyer_name     VARCHAR(50)  NOT NULL,
    order_dt       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total_amount   BIGINT       NOT NULL DEFAULT 0 COMMENT '상품구매금액',
    shipping_fee   BIGINT       NOT NULL DEFAULT 0,
    pay_amount     BIGINT       NOT NULL DEFAULT 0 COMMENT '최종 결제금액',
    pay_method     VARCHAR(10)  NOT NULL DEFAULT 'BANK' COMMENT 'BANK 무통장입금',
    order_status   VARCHAR(20)  NOT NULL DEFAULT 'BEFORE_DEPOSIT'
                   COMMENT 'BEFORE_DEPOSIT 입금전/PREPARING 배송준비중/SHIPPING 배송중/DELIVERED 배송완료/UNPAID_CANCELED 입금전취소/CANCEL_REQUESTED 취소처리중/CANCELED 주문취소/RETURNING 반품처리중/RETURNED 반품완료',
    depositor_name VARCHAR(50)  NULL,
    deposit_bank   VARCHAR(200) NULL COMMENT '입금계좌(은행 계좌번호 예금주)',
    paid_dt        DATETIME     NULL COMMENT '입금확인일시',
    shipped_dt     DATETIME     NULL COMMENT '배송중 처리일시(송장 입력)',
    delivered_dt   DATETIME     NULL COMMENT '배송완료 처리일시 (반품가능기간 7일의 기준)',
    purchase_confirm_yn CHAR(1) NOT NULL DEFAULT 'N' COMMENT '구매확정 Y/N (고객이 누르거나 배송완료 7일 후 자동)',
    confirm_dt     DATETIME     NULL COMMENT '구매확정일시',
    cancel_dt      DATETIME     NULL COMMENT '입금전취소/주문취소 완료일시',
    receiver_name  VARCHAR(50)  NOT NULL,
    receiver_phone VARCHAR(20)  NOT NULL,
    receiver_email VARCHAR(100) NULL,
    zip            VARCHAR(10)  NOT NULL,
    addr           VARCHAR(200) NOT NULL,
    addr_detail    VARCHAR(200) NULL,
    delivery_msg   VARCHAR(200) NULL,
    courier        VARCHAR(50)  NULL,
    tracking_no    VARCHAR(50)  NULL,
    upd_dt         DATETIME     NULL,
    PRIMARY KEY (order_id),
    UNIQUE KEY uk_order_no (order_no),
    KEY idx_order_member (member_id, order_dt),
    KEY idx_order_dt (order_dt),
    KEY idx_order_status (order_status),
    KEY idx_order_auto (order_status, purchase_confirm_yn)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='주문';

CREATE TABLE IF NOT EXISTS SHOP_ORDER_ITEM (
    item_id      BIGINT       NOT NULL AUTO_INCREMENT,
    order_id     BIGINT       NOT NULL,
    product_id   BIGINT       NULL COMMENT '상품이 삭제돼도 주문 이력은 남도록 FK 없음',
    product_code VARCHAR(20)  NULL,
    product_name VARCHAR(200) NOT NULL COMMENT '주문 당시 상품명(스냅샷)',
    price        BIGINT       NOT NULL COMMENT '주문 당시 판매가(스냅샷)',
    qty          INT          NOT NULL,
    image_path   VARCHAR(300) NULL,
    item_status  VARCHAR(20)  NOT NULL DEFAULT 'NORMAL'
                 COMMENT '상품별 반품상태: NORMAL 정상/RETURNING 반품처리중/RETURNED 반품완료/RETURN_REJECTED 반품불가',
    claim_id     BIGINT       NULL COMMENT '이 상품을 반품신청한 신청서(SHOP_ORDER_CLAIM). 반품 안 했으면 NULL',
    PRIMARY KEY (item_id),
    KEY idx_item_order (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='주문상품';

-- 취소/반품 신청서
--  · 취소: 주문당 1건 (부분취소 없음). 입금전취소는 환불할 돈이 없으므로 기록하지 않습니다.
--  · 반품: 주문당 여러 건 가능 (부분반품). 어떤 상품을 반품했는지는 SHOP_ORDER_ITEM.claim_id / item_status 에 기록
--          반품불가된 상품은 다시 반품신청할 수 없습니다.
--  · 환불계좌는 신청 시점의 회원 환불계좌를 복사해 둡니다(나중에 회원이 계좌를 바꿔도 신청 당시 계좌가 남도록).
CREATE TABLE IF NOT EXISTS SHOP_ORDER_CLAIM (
    claim_id           BIGINT        NOT NULL AUTO_INCREMENT,
    order_id           BIGINT        NOT NULL,
    claim_type         VARCHAR(10)   NOT NULL COMMENT 'CANCEL 취소(결제 후) / RETURN 반품',
    reason_type        VARCHAR(20)   NULL COMMENT '반품사유: DEFECT 제품불량/WRONG_ITEM 오배송/DAMAGED 파손/CHANGE_MIND 단순변심',
    content            VARCHAR(2000) NULL COMMENT '반품 내용(단순변심이면 없음)',
    refund_amount      BIGINT        NOT NULL DEFAULT 0 COMMENT '환불 예정 금액 (취소: 결제금액 / 반품: 반품한 상품 금액 합계)',
    refund_bank        VARCHAR(30)   NULL COMMENT '환불계좌 은행(신청 시점 복사본)',
    refund_account     VARCHAR(30)   NULL COMMENT '환불계좌 번호(신청 시점 복사본)',
    refund_holder      VARCHAR(50)   NULL COMMENT '환불계좌 예금주(신청 시점 복사본)',
    return_fee         BIGINT        NOT NULL DEFAULT 0 COMMENT '고객이 낸 반품 배송비(단순변심만, 신청 1건당 5000원)',
    fee_pay_method     VARCHAR(10)   NULL COMMENT '반품 배송비 결제수단 BANK 무통장입금',
    fee_deposit_bank   VARCHAR(200)  NULL COMMENT '반품 배송비 입금계좌',
    fee_depositor_name VARCHAR(50)   NULL COMMENT '반품 배송비 입금자명',
    req_dt             DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '신청일시',
    done_dt            DATETIME      NULL COMMENT '관리자 처리완료(주문취소/반품완료) 일시',
    reject_reason      VARCHAR(500)  NULL COMMENT '반품불가 사유(관리자 입력, 고객에게 보임)',
    reject_dt          DATETIME      NULL COMMENT '반품불가 처리일시',
    PRIMARY KEY (claim_id),
    KEY idx_claim_order (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='주문 취소/반품 신청';

CREATE TABLE IF NOT EXISTS SHOP_ORDER_CLAIM_IMAGE (
    image_id   BIGINT       NOT NULL AUTO_INCREMENT,
    claim_id   BIGINT       NOT NULL,
    image_path VARCHAR(300) NOT NULL COMMENT '/uploads/...',
    sort_no    INT          NOT NULL DEFAULT 0,
    PRIMARY KEY (image_id),
    KEY idx_claim_image (claim_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='반품 신청 첨부 사진';

CREATE TABLE IF NOT EXISTS SHOP_REVIEW (
    review_id     BIGINT       NOT NULL AUTO_INCREMENT,
    order_item_id BIGINT       NOT NULL,
    product_id    BIGINT       NULL,
    member_id     VARCHAR(50)  NOT NULL,
    content       VARCHAR(2000) NOT NULL,
    image_path    VARCHAR(300) NULL,
    reg_dt        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (review_id),
    UNIQUE KEY uk_review_item (order_item_id),
    KEY idx_review_product (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='상품후기';

CREATE TABLE IF NOT EXISTS SHOP_NOTICE (
    notice_id   BIGINT       NOT NULL AUTO_INCREMENT,
    title       VARCHAR(200) NOT NULL,
    content     MEDIUMTEXT   NULL,
    featured_yn CHAR(1)      NOT NULL DEFAULT 'N' COMMENT '대표 게시글(목록 최상단)',
    reg_dt      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    upd_dt      DATETIME     NULL,
    PRIMARY KEY (notice_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='공지사항';

CREATE TABLE IF NOT EXISTS SHOP_INQUIRY (
    inquiry_id BIGINT       NOT NULL AUTO_INCREMENT,
    member_id  VARCHAR(50)  NOT NULL,
    title      VARCHAR(200) NOT NULL,
    content    TEXT         NOT NULL,
    answer     TEXT         NULL,
    answer_dt  DATETIME     NULL,
    reg_dt     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (inquiry_id),
    KEY idx_inquiry_member (member_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='문의';

CREATE TABLE IF NOT EXISTS SHOP_BANNER (
    banner_id  BIGINT       NOT NULL AUTO_INCREMENT,
    image_path VARCHAR(300) NOT NULL COMMENT '배너 이미지(/uploads/...)',
    title      VARCHAR(100) NULL COMMENT '배너 위에 표시할 문구(선택)',
    link_url   VARCHAR(300) NULL COMMENT '클릭 시 이동 주소(선택): /products/1 또는 https://...',
    sort_no    INT          NOT NULL DEFAULT 0 COMMENT '표시 순서(작을수록 먼저)',
    active_yn  CHAR(1)      NOT NULL DEFAULT 'Y' COMMENT '사용 여부',
    reg_dt     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (banner_id),
    KEY idx_banner_sort (active_yn, sort_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='메인 배너';

CREATE TABLE IF NOT EXISTS SHOP_SETTING (
    setting_key   VARCHAR(50)  NOT NULL,
    setting_value VARCHAR(200) NOT NULL,
    PRIMARY KEY (setting_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='쇼핑몰 설정(키-값)';