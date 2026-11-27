-- 20261119_partial_return.sql : 부분반품 + 반품배송비 5,000원
--   1) 주문상품(SHOP_ORDER_ITEM)에 상품별 반품상태(item_status)와 반품신청서 번호(claim_id) 추가
--   2) 취소/반품 신청서(SHOP_ORDER_CLAIM)를 주문당 여러 건 가능하게 (UNIQUE 제거 → 일반 인덱스)
--   3) 이미 있던 반품 데이터를 상품별 상태로 옮김 (예전 반품은 주문 전체 반품이었으므로 그 주문의 모든 상품)
--
-- ★ 20261118_order_claim_refund.sql 을 먼저 실행한 뒤, 이 파일을 한 번 실행하세요. (두 번 실행해도 오류 없음)
--   아직 20261118 을 실행하지 않았다면: 20261118 → 20261119 순서로 실행.
--   반품배송비 5,000원은 application.yml 의 shop.return-shipping-fee 값이라 DB 변경은 없습니다.

-- 1) 상품별 반품상태
ALTER TABLE SHOP_ORDER_ITEM ADD COLUMN IF NOT EXISTS item_status VARCHAR(20) NOT NULL DEFAULT 'NORMAL'
    COMMENT '상품별 반품상태: NORMAL 정상/RETURNING 반품처리중/RETURNED 반품완료/RETURN_REJECTED 반품불가' AFTER image_path;
ALTER TABLE SHOP_ORDER_ITEM ADD COLUMN IF NOT EXISTS claim_id BIGINT NULL
    COMMENT '이 상품을 반품신청한 신청서(SHOP_ORDER_CLAIM). 반품 안 했으면 NULL' AFTER item_status;

-- 2) 신청서: 주문당 여러 건
ALTER TABLE SHOP_ORDER_CLAIM DROP INDEX IF EXISTS uk_claim_order;
CREATE INDEX IF NOT EXISTS idx_claim_order ON SHOP_ORDER_CLAIM (order_id);

-- 3) 기존 반품 신청서 → 그 주문의 모든 상품에 연결
UPDATE SHOP_ORDER_ITEM i
  JOIN SHOP_ORDER_CLAIM c ON c.order_id = i.order_id AND c.claim_type = 'RETURN'
   SET i.claim_id = c.claim_id,
       i.item_status = CASE WHEN c.reject_dt IS NOT NULL THEN 'RETURN_REJECTED'
                            WHEN c.done_dt   IS NOT NULL THEN 'RETURNED'
                            ELSE 'RETURNING' END
 WHERE i.claim_id IS NULL;

--    신청서 없이 반품처리중/반품완료였던 아주 예전 주문 → 상품 상태도 같게
UPDATE SHOP_ORDER_ITEM i
  JOIN SHOP_ORDER o ON o.order_id = i.order_id
   SET i.item_status = o.order_status
 WHERE i.item_status = 'NORMAL' AND o.order_status IN ('RETURNING', 'RETURNED');
