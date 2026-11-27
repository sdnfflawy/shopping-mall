package com.company.shop.mapper;

import com.company.shop.domain.Order;
import com.company.shop.domain.OrderClaim;
import com.company.shop.domain.OrderItem;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface OrderMapper {
    
    int touchSeq(@Param("d") String d);
    int selectSeq(@Param("d") String d);

    int insertOrder(Order o);
    int insertItem(OrderItem i);

    Order selectByNo(@Param("orderNo") String orderNo);
    List<OrderItem> selectItems(@Param("orderIds") List<Long> orderIds);

    List<Order> selectMyList(@Param("memberId") String memberId, @Param("status") String status,
                             @Param("from") String from, @Param("to") String to);

    List<Order> selectAdminList(@Param("from") String from, @Param("to") String to, @Param("qtype") String qtype,
                                @Param("q") String q, @Param("status") String status,
                                @Param("offset") int offset, @Param("size") int size);
    long countAdminList(@Param("from") String from, @Param("to") String to, @Param("qtype") String qtype,
                        @Param("q") String q, @Param("status") String status);

    List<Map<String, Object>> countByStatus(@Param("memberId") String memberId, @Param("recent") boolean recent);

    /** 지금 상태가 from 일 때만 to 로 변경. 반환값 0 이면 그 사이 다른 상태로 바뀐 것 */
    int changeStatus(@Param("orderNo") String orderNo, @Param("from") String from, @Param("to") String to,
                     @Param("courier") String courier, @Param("trackingNo") String trackingNo);
    int updateTracking(@Param("orderNo") String orderNo, @Param("courier") String courier, @Param("trackingNo") String trackingNo);
    int startReturn(@Param("orderNo") String orderNo, @Param("days") int days);
    int confirmPurchase(@Param("orderNo") String orderNo);
    int autoConfirm(@Param("days") int days);
    int autoCancelUnpaid(@Param("days") int days);
    long countOpenOrders(@Param("memberId") String memberId);

    // 취소/반품 신청
    int insertClaim(OrderClaim c);
    int insertClaimImage(@Param("claimId") Long claimId, @Param("imagePath") String imagePath, @Param("sortNo") int sortNo);
    List<OrderClaim> selectClaims(@Param("orderId") Long orderId);
    List<String> selectClaimImages(@Param("claimId") Long claimId);
    int completeClaim(@Param("orderId") Long orderId);
    int rejectClaim(@Param("orderId") Long orderId, @Param("reason") String reason);
    int markItemsReturning(@Param("orderId") Long orderId, @Param("claimId") Long claimId, @Param("itemIds") List<Long> itemIds);
    int finishReturningItems(@Param("orderId") Long orderId, @Param("status") String status);

}
