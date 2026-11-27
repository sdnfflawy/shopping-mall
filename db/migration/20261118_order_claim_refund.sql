-- 20261118_order_claim_refund.sql : (수정안) 반영
--   1) 회원 환불계좌(은행, 계좌번호, 예금주) 컬럼 추가, 이메일 선택 입력으로 변경(컬럼은 원래 NULL 허용이라 변경 없음)
--   2) 주문: 결제상태(pay_status) 컬럼 삭제 → 주문처리상태 하나로 관리
--            배송중/배송완료 처리일시, 구매확정(Y/N)·구매확정일시 컬럼 추가
--            주문처리상태 2개 추가: UNPAID_CANCELED(입금전취소), CANCEL_REQUESTED(취소처리중)
--   3) 취소/반품 신청 테이블(SHOP_ORDER_CLAIM), 반품 첨부사진 테이블(SHOP_ORDER_CLAIM_IMAGE) 추가
--
-- ★ 이미 쓰고 있는 DB에서 "한 번만" 직접 실행하세요. (HeidiSQL/DBeaver 에서 shopdb 선택 후 실행)
--   새 테이블 2개는 백엔드를 재시작하면 schema.sql 이 만들어 주지만,
--   기존 테이블에 컬럼을 추가/삭제하는 ALTER 는 자동으로 되지 않습니다.
--   (MariaDB 의 IF [NOT] EXISTS 를 써서 두 번 실행해도 오류가 나지 않게 했습니다)
--
-- ※ 개발용 DB라 데이터가 필요 없다면: DROP DATABASE shopdb; → db/init.sql 실행 → 백엔드 기동 으로 새로 만들어도 됩니다.

-- 1) 회원 환불계좌
ALTER TABLE SHOP_MEMBER ADD COLUMN IF NOT EXISTS refund_bank    VARCHAR(30) NULL COMMENT '환불계좌 은행' AFTER addr_detail;
ALTER TABLE SHOP_MEMBER ADD COLUMN IF NOT EXISTS refund_account VARCHAR(30) NULL COMMENT '환불계좌 번호' AFTER refund_bank;
ALTER TABLE SHOP_MEMBER ADD COLUMN IF NOT EXISTS refund_holder  VARCHAR(50) NULL COMMENT '환불계좌 예금주' AFTER refund_account;
ALTER TABLE SHOP_MEMBER MODIFY COLUMN email VARCHAR(100) NULL COMMENT '선택 입력';

-- 2) 주문
ALTER TABLE SHOP_ORDER ADD COLUMN IF NOT EXISTS shipped_dt   DATETIME NULL COMMENT '배송중 처리일시(송장 입력)' AFTER paid_dt;
ALTER TABLE SHOP_ORDER ADD COLUMN IF NOT EXISTS delivered_dt DATETIME NULL COMMENT '배송완료 처리일시 (반품가능기간 7일의 기준)' AFTER shipped_dt;
ALTER TABLE SHOP_ORDER ADD COLUMN IF NOT EXISTS purchase_confirm_yn CHAR(1) NOT NULL DEFAULT 'N' COMMENT '구매확정 Y/N (고객이 누르거나 배송완료 7일 후 자동)' AFTER delivered_dt;
ALTER TABLE SHOP_ORDER ADD COLUMN IF NOT EXISTS confirm_dt DATETIME NULL COMMENT '구매확정일시' AFTER purchase_confirm_yn;

--   이미 배송완료인 예전 주문은 배송완료일시가 없으므로 마지막 수정일시(없으면 주문일시)로 채웁니다.
--   (이 날짜 + 7일이 지난 주문은 백엔드 기동 1분 뒤 자동 구매확정됩니다)
UPDATE SHOP_ORDER SET delivered_dt = IFNULL(upd_dt, order_dt)
 WHERE order_status IN ('DELIVERED', 'RETURNING', 'RETURNED') AND delivered_dt IS NULL;

--   예전 "주문취소" 중 입금확인(paid_dt)이 없던 주문은 새 상태값 '입금전취소'로 옮깁니다.
UPDATE SHOP_ORDER SET order_status = 'UNPAID_CANCELED'
 WHERE order_status = 'CANCELED' AND paid_dt IS NULL;

ALTER TABLE SHOP_ORDER DROP COLUMN IF EXISTS pay_status;
-- 자동 처리(입금기한/구매확정) 조회용 인덱스
CREATE INDEX IF NOT EXISTS idx_order_auto ON SHOP_ORDER (order_status, purchase_confirm_yn);

ALTER TABLE SHOP_ORDER MODIFY COLUMN order_status VARCHAR(20) NOT NULL DEFAULT 'BEFORE_DEPOSIT'
    COMMENT 'BEFORE_DEPOSIT 입금전/PREPARING 배송준비중/SHIPPING 배송중/DELIVERED 배송완료/UNPAID_CANCELED 입금전취소/CANCEL_REQUESTED 취소처리중/CANCELED 주문취소/RETURNING 반품처리중/RETURNED 반품완료';

-- 3) 취소/반품 신청
CREATE TABLE IF NOT EXISTS SHOP_ORDER_CLAIM (
    claim_id           BIGINT        NOT NULL AUTO_INCREMENT,
    order_id           BIGINT        NOT NULL,
    claim_type         VARCHAR(10)   NOT NULL COMMENT 'CANCEL 취소(결제 후) / RETURN 반품',
    reason_type        VARCHAR(20)   NULL COMMENT '반품사유: DEFECT 제품불량/WRONG_ITEM 오배송/DAMAGED 파손/CHANGE_MIND 단순변심',
    content            VARCHAR(2000) NULL COMMENT '반품 내용(단순변심이면 없음)',
    refund_amount      BIGINT        NOT NULL DEFAULT 0 COMMENT '환불 예정 금액',
    refund_bank        VARCHAR(30)   NULL COMMENT '환불계좌 은행(신청 시점 복사본)',
    refund_account     VARCHAR(30)   NULL COMMENT '환불계좌 번호(신청 시점 복사본)',
    refund_holder      VARCHAR(50)   NULL COMMENT '환불계좌 예금주(신청 시점 복사본)',
    return_fee         BIGINT        NOT NULL DEFAULT 0 COMMENT '고객이 낸 반품 배송비(단순변심만)',
    fee_pay_method     VARCHAR(10)   NULL COMMENT '반품 배송비 결제수단 BANK 무통장입금',
    fee_deposit_bank   VARCHAR(200)  NULL COMMENT '반품 배송비 입금계좌',
    fee_depositor_name VARCHAR(50)   NULL COMMENT '반품 배송비 입금자명',
    req_dt             DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '신청일시',
    done_dt            DATETIME      NULL COMMENT '관리자 처리완료(주문취소/반품완료) 일시',
    reject_reason      VARCHAR(500)  NULL COMMENT '반품불가 사유(관리자 입력, 고객에게 보임)',
    reject_dt          DATETIME      NULL COMMENT '반품불가 처리일시',
    PRIMARY KEY (claim_id),
    UNIQUE KEY uk_claim_order (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='주문 취소/반품 신청';

CREATE TABLE IF NOT EXISTS SHOP_ORDER_CLAIM_IMAGE (
    image_id   BIGINT       NOT NULL AUTO_INCREMENT,
    claim_id   BIGINT       NOT NULL,
    image_path VARCHAR(300) NOT NULL COMMENT '/uploads/...',
    sort_no    INT          NOT NULL DEFAULT 0,
    PRIMARY KEY (image_id),
    KEY idx_claim_image (claim_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='반품 신청 첨부 사진';
