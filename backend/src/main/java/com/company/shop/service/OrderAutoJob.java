package com.company.shop.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 주문 자동 처리 (1시간마다, 서버 기동 1분 후 첫 실행)
 *  - 주문 후 7일(shop.deposit-days) 동안 입금하지 않은 주문 → 입금전취소
 *  - 배송완료 후 7일(shop.return-days)이 지난 주문 → 구매확정 (이후 반품 불가)
 * 서버가 꺼져 있던 동안 밀린 주문도 다음 실행 때 한꺼번에 처리됩니다.
 * 반품신청은 서버가 "배송완료 후 7일 이내"를 직접 다시 확인하므로, 자동 처리가 조금 늦어도 7일이 지난 반품은 막힙니다.
 */
@Component
public class OrderAutoJob {

    private static final Logger log = LoggerFactory.getLogger(OrderAutoJob.class);

    private final OrderService orderService;

    public OrderAutoJob(OrderService orderService) {
        this.orderService = orderService;
    }

    @Scheduled(initialDelay = 60 * 1000, fixedDelay = 60 * 60 * 1000)
    public void run() {
        try {
            int canceled = orderService.autoCancelUnpaid();
            int confirmed = orderService.autoConfirm();
            if (canceled > 0 || confirmed > 0) {
                log.info("주문 자동 처리: 입금기한 경과 입금전취소 {}건, 자동 구매확정 {}건", canceled, confirmed);
            }
        } catch (Exception e) {
            log.error("주문 자동 처리 실패", e);
        }
    }

}
