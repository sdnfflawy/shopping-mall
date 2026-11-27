package com.company.shop.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** @Scheduled 작업(OrderAutoJob: 자동 입금전취소 / 자동 구매확정)을 켭니다 */
@Configuration
@EnableScheduling
public class SchedulingConfig {
}
