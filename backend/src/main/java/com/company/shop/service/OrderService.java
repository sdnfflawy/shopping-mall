package com.company.shop.service;

import com.company.shop.common.BizException;
import com.company.shop.common.PageResult;
import com.company.shop.common.Valid;
import com.company.shop.domain.*;
import com.company.shop.mapper.CartMapper;
import com.company.shop.mapper.MemberMapper;
import com.company.shop.mapper.OrderMapper;
import com.company.shop.mapper.ProductMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class OrderService {

    /*
     * 주문처리상태 흐름 (무통장입금 기준)
     *
     *   [정상]  입금전 ──(관리자 입금확인)──▶ 배송준비중 ──(관리자 택배사/송장 입력)──▶ 배송중 ──(관리자)──▶ 배송완료
     *
     *   [취소]  입금전     ──(고객 취소)────────────────────────▶ 입금전취소 (바로 끝. 환불할 돈 없음)
     *           입금전     ──(관리자 취소: 미입금 등)───────────▶ 입금전취소
     *           배송준비중 ──(고객 취소)──▶ 취소처리중 ──(관리자 환불 후)──▶ 주문취소
     *           배송준비중 ──(관리자 취소: 품절 등, 환불 후)────────────────▶ 주문취소
     *           배송중     : 고객은 아무것도 못 함
     *
     *   [반품]  상품을 골라서 반품(부분반품). 배송완료 후 7일 이내, 구매확정 전에는 남은 상품을 또 반품할 수 있음
     *           배송완료 ──(고객 반품신청: 고른 상품들)──▶ 반품처리중
     *              ├─(관리자 [반품완료])─▶ 주문의 모든 상품이 반품완료면 [반품완료], 아니면 다시 [배송완료](부분반품)
     *              └─(관리자 [반품불가])─▶ [배송완료] (그 상품들은 다시 반품 불가)
     *           단순변심은 신청 1건당 반품배송비 5,000원 (상품 개수와 무관)
     */
    public static final String BEFORE_DEPOSIT = "BEFORE_DEPOSIT";     // 입금전
    public static final String PREPARING = "PREPARING";               // 배송준비중
    public static final String SHIPPING = "SHIPPING";                 // 배송중
    public static final String DELIVERED = "DELIVERED";               // 배송완료
    public static final String UNPAID_CANCELED = "UNPAID_CANCELED";   // 입금전취소
    public static final String CANCEL_REQUESTED = "CANCEL_REQUESTED"; // 취소처리중 (결제 후 고객 취소 → 관리자 환불 대기)
    public static final String CANCELED = "CANCELED";                 // 주문취소 (환불 완료)
    public static final String RETURNING = "RETURNING";               // 반품처리중
    public static final String RETURNED = "RETURNED";                 // 반품완료
    public static final List<String> ALL = Arrays.asList(BEFORE_DEPOSIT, PREPARING, SHIPPING, DELIVERED,
            UNPAID_CANCELED, CANCEL_REQUESTED, CANCELED, RETURNING, RETURNED);

    /** 반품사유 */
    public static final String CHANGE_MIND = "CHANGE_MIND";     // 단순변심 (반품배송비 고객 부담)
    public static final List<String> RETURN_REASONS = Arrays.asList("DEFECT", "WRONG_ITEM", "DAMAGED", CHANGE_MIND);
    public static final int MAX_RETURN_IMAGES = 5;

    /** 주문상품(줄)별 반품상태 SHOP_ORDER_ITEM.item_status. (RETURNING / RETURNED 는 주문 상태와 같은 글자) */
    public static final String ITEM_NORMAL = "NORMAL";
    public static final String ITEM_REJECTED = "RETURN_REJECTED";

    /** 상태 이름(메시지용). 화면용 이름은 frontend/src/utils/format.js 의 ORDER_STATUS */
    public static final Map<String, String> NAMES = new LinkedHashMap<String, String>();
    /** 관리자가 [주문처리상태 변경]으로 바꿀 수 있는 다음 상태 (현재 상태 → 가능한 상태들) */
    public static final Map<String, List<String>> ADMIN_NEXT = new LinkedHashMap<String, List<String>>();
    static {
        NAMES.put(BEFORE_DEPOSIT, "입금전");
        NAMES.put(PREPARING, "배송준비중");
        NAMES.put(SHIPPING, "배송중");
        NAMES.put(DELIVERED, "배송완료");
        NAMES.put(UNPAID_CANCELED, "입금전취소");
        NAMES.put(CANCEL_REQUESTED, "취소처리중");
        NAMES.put(CANCELED, "주문취소");
        NAMES.put(RETURNING, "반품처리중");
        NAMES.put(RETURNED, "반품완료");
        ADMIN_NEXT.put(BEFORE_DEPOSIT, Arrays.asList(PREPARING, UNPAID_CANCELED));      // 입금확인 / 미입금 취소
        ADMIN_NEXT.put(PREPARING, Arrays.asList(SHIPPING, BEFORE_DEPOSIT, CANCELED));   // 송장입력 / 입금확인 되돌리기 / 품절 등으로 환불 후 취소
        ADMIN_NEXT.put(SHIPPING, Arrays.asList(DELIVERED));
        ADMIN_NEXT.put(CANCEL_REQUESTED, Arrays.asList(CANCELED));                      // 환불 후 주문취소
        ADMIN_NEXT.put(RETURNING, Arrays.asList(RETURNED));                             // 환불 후 반품완료 (반품불가는 별도 버튼)
    }

    private final OrderMapper orderMapper;
    private final ProductMapper productMapper;
    private final CartMapper cartMapper;
    private final MemberMapper memberMapper;

    @Value("${shop.shipping-fee:0}")
    private long shippingFee;
    @Value("${shop.bank-accounts}")
    private String bankAccountsRaw;
    @Value("${shop.return-shipping-fee:5000}")
    private long returnShippingFee;
    @Value("${shop.return-days:7}")
    private int returnDays;             // 배송완료 후 반품 가능 기간(일). 지나면 자동 구매확정
    @Value("${shop.deposit-days:7}")
    private int depositDays;            // 주문 후 입금 기한(일). 지나면 자동 입금전취소

    public OrderService(OrderMapper orderMapper, ProductMapper productMapper, CartMapper cartMapper,
                        MemberMapper memberMapper) {
        this.orderMapper = orderMapper;
        this.productMapper = productMapper;
        this.cartMapper = cartMapper;
        this.memberMapper = memberMapper;
    }

    public List<String> bankAccounts() {
        List<String> r = new ArrayList<String>();
        for (String s : bankAccountsRaw.split(",")) {
            if (!s.trim().isEmpty()) {
                r.add(s.trim());
            }
        }
        return r;
    }

    public long getShippingFee() {
        return shippingFee;
    }

    public long getReturnShippingFee() {
        return returnShippingFee;
    }

    public int getReturnDays() {
        return returnDays;
    }

    public int getDepositDays() {
        return depositDays;
    }

    // ================= 회원 =================

    /** 주문(결제하기). 금액은 화면이 보낸 값을 믿지 않고 DB의 판매가로 서버가 다시 계산합니다. */
    @Transactional
    public Order create(String memberId, OrderRequest req) {
        if (req == null || req.getItems() == null || req.getItems().isEmpty()) {
            throw new BizException("주문할 상품이 없습니다.");
        }
        Member me = memberMapper.selectById(memberId);
        if (me == null) {
            throw new BizException(401, "로그인이 필요합니다.");
        }
        String receiver = Valid.required(req.getReceiverName(), "받는사람", 50);
        String phone = Valid.phone(req.getReceiverPhone());
        String email = Valid.optional(req.getReceiverEmail(), "이메일", 100);
        String zip = Valid.required(req.getZip(), "우편번호", 10);
        String addr = Valid.required(req.getAddr(), "주소", 200);
        String addrDetail = Valid.optional(req.getAddrDetail(), "상세주소", 200);
        String msg = Valid.optional(req.getDeliveryMsg(), "배송 요청사항", 200);
        String bank = Valid.required(req.getDepositBank(), "입금은행", 200);
        if (!bankAccounts().contains(bank)) {
            throw new BizException("입금은행 정보가 올바르지 않습니다.");
        }
        String depositor = Valid.required(req.getDepositorName(), "입금자명", 50);

        Map<Long, Integer> qtyById = new LinkedHashMap<Long, Integer>();
        for (OrderLine l : req.getItems()) {
            if (l.getProductId() == null || l.getQty() == null || l.getQty() < 1) {
                throw new BizException("상품 수량이 올바르지 않습니다.");
            }
            Integer old = qtyById.get(l.getProductId());
            int sum = (old == null ? 0 : old) + l.getQty();
            if (sum > 99) {
                throw new BizException("상품당 최대 99개까지 주문할 수 있습니다.");
            }
            qtyById.put(l.getProductId(), sum);
        }
        Map<Long, Product> pm = new HashMap<Long, Product>();
        for (Product p : productMapper.selectByIds(new ArrayList<Long>(qtyById.keySet()))) {
            pm.put(p.getProductId(), p);
        }

        long total = 0;
        List<OrderItem> items = new ArrayList<OrderItem>();
        for (Map.Entry<Long, Integer> e : qtyById.entrySet()) {
            Product p = pm.get(e.getKey());
            if (p == null || !ProductService.ON.equals(p.getStatus())) {
                throw new BizException("현재 구매할 수 없는 상품이 포함되어 있습니다."
                        + (p == null ? "" : " (" + p.getName() + ")"));
            }
            OrderItem it = new OrderItem();
            it.setProductId(p.getProductId());
            it.setProductCode(p.getProductCode());
            it.setProductName(p.getName());
            it.setPrice(p.getPrice());
            it.setQty(e.getValue());
            it.setImagePath(p.getImagePath());
            items.add(it);
            total += p.getPrice() * e.getValue();
        }

        String d = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);   // yyyyMMdd
        orderMapper.touchSeq(d);
        String orderNo = d + "-" + String.format("%07d", orderMapper.selectSeq(d));

        Order o = new Order();
        o.setOrderNo(orderNo);
        o.setMemberId(memberId);
        o.setBuyerName(me.getName());
        o.setTotalAmount(total);
        o.setShippingFee(shippingFee);
        o.setPayAmount(total + shippingFee);
        o.setPayMethod("BANK");
        o.setOrderStatus(BEFORE_DEPOSIT);
        o.setDepositorName(depositor);
        o.setDepositBank(bank);
        o.setReceiverName(receiver);
        o.setReceiverPhone(phone);
        o.setReceiverEmail(email);
        o.setZip(zip);
        o.setAddr(addr);
        o.setAddrDetail(addrDetail);
        o.setDeliveryMsg(msg);
        orderMapper.insertOrder(o);
        for (OrderItem it : items) {
            it.setOrderId(o.getOrderId());
            orderMapper.insertItem(it);
        }
        if (Boolean.TRUE.equals(req.getFromCart())) {
            cartMapper.deleteMany(memberId, new ArrayList<Long>(qtyById.keySet()));
        }
        return detail(memberId, orderNo);
    }

    public Order detail(String memberId, String orderNo) {
        Order o = orderMapper.selectByNo(orderNo);
        if (o == null || !o.getMemberId().equals(memberId)) {
            throw new BizException("주문 정보를 찾을 수 없습니다.");
        }
        fill(Collections.singletonList(o));
        decorate(o);
        return o;
    }

    public List<Order> list(String memberId, String status, String from, String to) {
        List<Order> list = orderMapper.selectMyList(memberId, ALL.contains(status) ? status : null,
                date(from), date(to));
        fill(list);
        return list;
    }

    /** 마이페이지: 최근 3개월 주문처리 현황 + 최근 주문 3건 */
    public Map<String, Object> summary(String memberId) {
        Map<String, Object> r = new LinkedHashMap<String, Object>();
        r.put("counts", counts(memberId, true));
        List<Order> recent = orderMapper.selectMyList(memberId, null, null, null);
        if (recent.size() > 3) {
            recent = new ArrayList<Order>(recent.subList(0, 3));
        }
        fill(recent);
        r.put("recent", recent);
        return r;
    }

    // ================= 회원: 취소 / 반품 / 구매확정 =================

    /**
     * 고객 주문취소
     *  - 입금전   : 조건 없이 바로 [입금전취소] (환불할 돈이 없으므로 환불계좌 불필요)
     *  - 배송준비중: 이미 입금했으므로 [취소처리중] → 관리자가 환불계좌로 송금 후 [주문취소]
     *               환불계좌가 있어야 신청 가능. 신청 시점의 환불계좌를 신청서(SHOP_ORDER_CLAIM)에 복사
     *  - 배송중 이후: 취소 불가
     * @return 바뀐 상태값
     */
    @Transactional
    public String cancel(String memberId, String orderNo) {
        Order o = detail(memberId, orderNo);
        String st = o.getOrderStatus();
        if (BEFORE_DEPOSIT.equals(st)) {
            if (orderMapper.changeStatus(orderNo, BEFORE_DEPOSIT, UNPAID_CANCELED, null, null) == 0) {
                throw new BizException(cancelBlocked(currentStatus(orderNo)));
            }
            return UNPAID_CANCELED;
        }
        if (PREPARING.equals(st)) {
            Member me = requireRefundAccount(memberId);
            if (orderMapper.changeStatus(orderNo, PREPARING, CANCEL_REQUESTED, null, null) == 0) {
                throw new BizException(cancelBlocked(currentStatus(orderNo)));   // 그 사이 관리자가 송장을 넣은 경우 등
            }
            orderMapper.insertClaim(newClaim(o, "CANCEL", me, o.getPayAmount()));
            return CANCEL_REQUESTED;
        }
        throw new BizException(cancelBlocked(st));
    }

    /**
     * 고객 반품신청 (배송완료 + 구매확정 전 + 배송완료 후 7일 이내)
     *  - 반품할 상품을 고름(부분반품). 아직 반품하지 않은 상품(NORMAL)만 고를 수 있음
     *  - 제품불량/오배송/파손: 내용 + 사진(1~5장) 필수, 반품배송비 없음
     *  - 단순변심          : 내용/사진 없음, 반품배송비 5,000원(신청 1건당)을 무통장입금으로 결제
     *  신청 즉시 주문은 [반품처리중]. 앞 신청이 처리될 때까지 다음 반품신청은 할 수 없음.
     */
    @Transactional
    public void requestReturn(String memberId, String orderNo, ReturnRequest req) {
        Order o = detail(memberId, orderNo);
        String blocked = returnBlocked(o);
        if (blocked != null) {
            throw new BizException(blocked);
        }
        if (req == null || !RETURN_REASONS.contains(req.getReasonType())) {
            throw new BizException("반품사유를 선택하세요.");
        }
        // 반품할 상품: 이 주문의 상품이면서 아직 반품하지 않은(NORMAL) 상품만
        Map<Long, OrderItem> normal = new LinkedHashMap<Long, OrderItem>();
        for (OrderItem it : o.getItems()) {
            if (ITEM_NORMAL.equals(it.getItemStatus())) {
                normal.put(it.getItemId(), it);
            }
        }
        List<Long> itemIds = new ArrayList<Long>();
        long refund = 0;
        if (req.getItemIds() != null) {
            for (Long id : req.getItemIds()) {
                if (id == null || itemIds.contains(id)) {
                    continue;
                }
                OrderItem it = normal.get(id);
                if (it == null) {
                    throw new BizException("반품할 수 없는 상품이 포함되어 있습니다. (이미 반품했거나 반품불가된 상품)");
                }
                itemIds.add(id);
                refund += it.getPrice() * it.getQty();
            }
        }
        if (itemIds.isEmpty()) {
            throw new BizException("반품할 상품을 선택하세요.");
        }
        Member me = requireRefundAccount(memberId);

        OrderClaim c = newClaim(o, "RETURN", me, refund);
        c.setReasonType(req.getReasonType());
        List<String> images = new ArrayList<String>();
        if (CHANGE_MIND.equals(req.getReasonType())) {
            String bank = Valid.required(req.getFeeDepositBank(), "입금은행", 200);
            if (!bankAccounts().contains(bank)) {
                throw new BizException("입금은행 정보가 올바르지 않습니다.");
            }
            c.setReturnFee(returnShippingFee);
            c.setFeePayMethod("BANK");
            c.setFeeDepositBank(bank);
            c.setFeeDepositorName(Valid.required(req.getFeeDepositorName(), "입금자명", 50));
        } else {
            c.setContent(Valid.required(req.getContent(), "반품 내용", 2000));
            if (req.getImages() != null) {
                for (String path : req.getImages()) {
                    String v = Valid.imagePath(path);
                    if (v != null && !images.contains(v)) {
                        images.add(v);
                    }
                }
            }
            if (images.isEmpty()) {
                throw new BizException("반품 사유를 확인할 수 있는 사진을 1장 이상 올려주세요.");
            }
            if (images.size() > MAX_RETURN_IMAGES) {
                throw new BizException("사진은 최대 " + MAX_RETURN_IMAGES + "장까지 올릴 수 있습니다.");
            }
        }
        if (orderMapper.startReturn(orderNo, returnDays) == 0) {
            Order now = detail(memberId, orderNo);
            String why = returnBlocked(now);
            throw new BizException(why != null ? why : "반품을 신청할 수 없는 주문입니다.");
        }
        orderMapper.insertClaim(c);
        if (orderMapper.markItemsReturning(o.getOrderId(), c.getClaimId(), itemIds) != itemIds.size()) {
            // 같은 상품을 두 창에서 동시에 신청한 경우 등. 예외 → 위 작업까지 모두 취소(롤백)
            throw new BizException("이미 반품신청된 상품이 있습니다. 화면을 새로고침한 뒤 다시 확인해주세요.");
        }
        for (int i = 0; i < images.size(); i++) {
            orderMapper.insertClaimImage(c.getClaimId(), images.get(i), i);
        }
    }

    /** 고객 구매확정: 이후 반품 불가 */
    @Transactional
    public void confirmPurchase(String memberId, String orderNo) {
        Order o = detail(memberId, orderNo);
        if (!DELIVERED.equals(o.getOrderStatus())) {
            throw new BizException("배송완료된 주문만 구매확정할 수 있습니다. (현재 상태: " + name(o.getOrderStatus()) + ")");
        }
        if ("Y".equals(o.getPurchaseConfirmYn()) || orderMapper.confirmPurchase(orderNo) == 0) {
            throw new BizException("이미 구매확정된 주문입니다.");
        }
    }

    // ================= 자동 처리 (OrderAutoJob 이 1시간마다 호출) =================

    /** 주문 후 7일이 지나도록 입금하지 않은 주문 → 입금전취소 */
    @Transactional
    public int autoCancelUnpaid() {
        return orderMapper.autoCancelUnpaid(depositDays);
    }

    /** 배송완료 후 7일이 지난 주문 → 구매확정 */
    @Transactional
    public int autoConfirm() {
        return orderMapper.autoConfirm(returnDays);
    }

    // ================= 관리자 =================

    public PageResult<Order> adminList(String from, String to, String qtype, String q, String status,
                                       Integer page, Integer size) {
        int p = Valid.page(page);
        int s = Valid.size(size, 20, 100);
        String st = ALL.contains(status) ? status : null;
        String kw = q == null ? null : q.trim();
        List<Order> list = orderMapper.selectAdminList(date(from), date(to), qtype, kw, st, (p - 1) * s, s);
        for (Order o : list) {
            summarize(o);
        }
        return PageResult.of(list, orderMapper.countAdminList(date(from), date(to), qtype, kw, st), p, s);
    }

    /** 엑셀 다운로드 한 번에 담는 최대 행 수 (너무 큰 요청으로 서버가 멈추지 않도록) */
    private static final int EXCEL_MAX_ROWS = 100000;

    /** 관리자 엑셀 다운로드용: 검색 조건은 목록과 같고, 페이지 구분 없이 전부(최대 EXCEL_MAX_ROWS) 돌려줍니다 */
    public List<Order> adminExcelList(String from, String to, String qtype, String q, String status) {
        String st = ALL.contains(status) ? status : null;
        String kw = q == null ? null : q.trim();
        List<Order> list = orderMapper.selectAdminList(date(from), date(to), qtype, kw, st, 0, EXCEL_MAX_ROWS);
        for (Order o : list) {
            summarize(o);
        }
        return list;
    }

    public Order adminGet(String orderNo) {
        Order o = orderMapper.selectByNo(orderNo);
        if (o == null) {
            throw new BizException("주문 정보를 찾을 수 없습니다.");
        }
        fill(Collections.singletonList(o));
        decorate(o);
        Member m = memberMapper.selectById(o.getMemberId());      // 회원의 "현재" 환불계좌(참고용)
        if (m != null) {
            o.setMemberRefundBank(m.getRefundBank());
            o.setMemberRefundAccount(m.getRefundAccount());
            o.setMemberRefundHolder(m.getRefundHolder());
        }
        return o;
    }

    /**
     * 관리자 주문처리상태 변경 ([변경] 버튼, [입금확인]/[주문취소]/[배송완료]/[반품완료] 버튼 모두 여기로)
     * expected = 관리자 화면에 떠 있던 상태. DB 상태와 다르면 그 사이 고객이 취소/반품한 것이므로 막습니다.
     */
    @Transactional
    public void adminChangeStatus(String orderNo, AdminOrderRequest req) {
        if (req == null || !ALL.contains(req.getStatus())) {
            throw new BizException("바꿀 주문처리상태를 선택하세요.");
        }
        Order o = adminGet(orderNo);
        String cur = o.getOrderStatus();
        String to = req.getStatus();
        if (req.getExpected() != null && !req.getExpected().equals(cur)) {
            throw new BizException(adminChanged(cur));
        }
        List<String> next = ADMIN_NEXT.get(cur);
        if (next == null || !next.contains(to)) {
            throw new BizException("'" + name(cur) + "' 상태에서는 '" + name(to) + "'(으)로 바꿀 수 없습니다.");
        }
        String courier = null, trackingNo = null;
        if (SHIPPING.equals(to)) {
            courier = Valid.required(req.getCourier(), "택배사", 50);
            trackingNo = Valid.required(req.getTrackingNo(), "송장번호", 50);
        }
        if (RETURNING.equals(cur) && RETURNED.equals(to)) {
            finishReturn(o);                    // 부분반품이면 결과가 '배송완료'가 될 수 있어 따로 처리
            return;
        }
        if (orderMapper.changeStatus(orderNo, cur, to, courier, trackingNo) == 0) {
            throw new BizException(adminChanged(currentStatus(orderNo)));
        }
        if (CANCELED.equals(to)) {
            orderMapper.completeClaim(o.getOrderId());
        }
    }

    /**
     * [반품완료] 이번 반품신청의 상품들을 반품완료로.
     * 주문의 모든 상품이 반품완료면 주문도 [반품완료], 남은 상품이 있으면 다시 [배송완료](부분반품, 남은 상품은 7일 안에 또 반품 가능)
     */
    private void finishReturn(Order o) {
        String next = RETURNED;
        for (OrderItem it : o.getItems()) {
            if (!RETURNED.equals(it.getItemStatus()) && !RETURNING.equals(it.getItemStatus())) {
                next = DELIVERED;               // 반품 안 한 상품(정상/반품불가)이 남아 있음
                break;
            }
        }
        if (orderMapper.changeStatus(o.getOrderNo(), RETURNING, next, null, null) == 0) {
            throw new BizException(adminChanged(currentStatus(o.getOrderNo())));
        }
        orderMapper.finishReturningItems(o.getOrderId(), RETURNED);
        orderMapper.completeClaim(o.getOrderId());
    }

    /** 배송중 상태에서 택배사/송장번호만 수정 */
    @Transactional
    public void adminUpdateTracking(String orderNo, AdminOrderRequest req) {
        adminGet(orderNo);
        String courier = Valid.required(req == null ? null : req.getCourier(), "택배사", 50);
        String trackingNo = Valid.required(req.getTrackingNo(), "송장번호", 50);
        if (orderMapper.updateTracking(orderNo, courier, trackingNo) == 0) {
            throw new BizException("배송중 상태에서만 송장 정보를 수정할 수 있습니다. (현재 상태: " + name(currentStatus(orderNo)) + ")");
        }
    }

    /** 반품불가: 반품처리중 → 배송완료로 되돌리고 사유를 남김 (고객 주문상세에 표시). 거절된 상품은 다시 반품신청 불가 */
    @Transactional
    public void adminRejectReturn(String orderNo, AdminOrderRequest req) {
        Order o = adminGet(orderNo);
        String reason = Valid.required(req == null ? null : req.getReason(), "반품불가 사유", 500);
        if (req.getExpected() != null && !req.getExpected().equals(o.getOrderStatus())) {
            throw new BizException(adminChanged(o.getOrderStatus()));
        }
        if (!RETURNING.equals(o.getOrderStatus())) {
            throw new BizException("반품처리중인 주문만 반품불가 처리할 수 있습니다. (현재 상태: " + name(o.getOrderStatus()) + ")");
        }
        if (orderMapper.changeStatus(orderNo, RETURNING, DELIVERED, null, null) == 0) {
            throw new BizException(adminChanged(currentStatus(orderNo)));
        }
        orderMapper.finishReturningItems(o.getOrderId(), ITEM_REJECTED);   // 이 상품들은 다시 반품신청 불가
        orderMapper.rejectClaim(o.getOrderId(), reason);
    }

    /** 상태별 주문 건수 (memberId == null 이면 전체) */
    public Map<String, Long> counts(String memberId, boolean recent) {
        Map<String, Long> r = new LinkedHashMap<String, Long>();
        for (String s : ALL) {
            r.put(s, 0L);
        }
        for (Map<String, Object> row : orderMapper.countByStatus(memberId, recent)) {
            r.put((String) row.get("status"), ((Number) row.get("cnt")).longValue());
        }
        return r;
    }

    // ================= 내부 도우미 =================

    private String name(String status) {
        String n = NAMES.get(status);
        return n == null ? String.valueOf(status) : n;
    }

    private String currentStatus(String orderNo) {
        Order o = orderMapper.selectByNo(orderNo);
        return o == null ? null : o.getOrderStatus();
    }

    /** 고객이 취소할 수 없는 이유 */
    private String cancelBlocked(String st) {
        if (SHIPPING.equals(st) || DELIVERED.equals(st)) {
            return "배송이 시작된 상품은 취소할 수 없습니다. 배송완료 후 반품을 신청해주세요.";
        }
        if (CANCEL_REQUESTED.equals(st)) {
            return "이미 취소 신청된 주문입니다.";
        }
        if (UNPAID_CANCELED.equals(st) || CANCELED.equals(st)) {
            return "이미 취소된 주문입니다.";
        }
        if (RETURNING.equals(st) || RETURNED.equals(st)) {
            return "반품 신청된 주문은 취소할 수 없습니다.";
        }
        return "주문 상태가 '" + name(st) + "'(으)로 바뀌어 취소할 수 없습니다.";
    }

    /** 반품할 수 없는 이유 (가능하면 null) */
    private String returnBlocked(Order o) {
        if (RETURNING.equals(o.getOrderStatus())) {
            return "처리 중인 반품신청이 있습니다. 앞 신청이 처리된 뒤 다른 상품을 반품할 수 있습니다.";
        }
        if (!DELIVERED.equals(o.getOrderStatus())) {
            return "배송완료된 주문만 반품할 수 있습니다. (현재 상태: " + name(o.getOrderStatus()) + ")";
        }
        if ("Y".equals(o.getPurchaseConfirmYn())) {
            return "구매확정된 주문은 반품할 수 없습니다.";
        }
        if (!hasNormalItem(o)) {
            return "반품할 수 있는 상품이 없습니다. (모두 반품했거나 반품불가된 상품)";
        }
        if (!Boolean.TRUE.equals(o.getReturnable())) {
            return "배송완료 후 " + returnDays + "일이 지나 반품할 수 없습니다.";
        }
        return null;
    }

    /** 관리자가 보던 화면과 실제 상태가 다를 때 메시지 */
    private String adminChanged(String cur) {
        String msg;
        if (CANCEL_REQUESTED.equals(cur)) {
            msg = "고객이 취소를 신청한 주문입니다. (현재 상태: 취소처리중)";
        } else if (UNPAID_CANCELED.equals(cur) || CANCELED.equals(cur)) {
            msg = "취소 처리된 주문입니다. (현재 상태: " + name(cur) + ")";
        } else if (RETURNING.equals(cur)) {
            msg = "고객이 반품을 신청한 주문입니다. (현재 상태: 반품처리중)";
        } else {
            msg = "주문 상태가 이미 '" + name(cur) + "'(으)로 바뀌었습니다.";
        }
        return msg + "\n주문 정보를 다시 불러옵니다.";
    }

    /** 환불받을 계좌가 회원정보에 있어야 결제 후 취소/반품 신청 가능 */
    private Member requireRefundAccount(String memberId) {
        Member me = memberMapper.selectById(memberId);
        if (me == null || me.getRefundBank() == null || me.getRefundAccount() == null || me.getRefundHolder() == null) {
            throw new BizException("환불받을 계좌 정보가 없습니다.\n내정보수정에서 환불계좌(은행, 계좌번호, 예금주)를 먼저 입력해주세요.");
        }
        return me;
    }

    /** 신청서: 환불 예정 금액과 "신청 시점"의 환불계좌를 복사해 둠 (이후 회원이 계좌를 바꿔도 그대로) */
    private OrderClaim newClaim(Order o, String type, Member me, long refundAmount) {
        OrderClaim c = new OrderClaim();
        c.setOrderId(o.getOrderId());
        c.setClaimType(type);
        c.setRefundAmount(refundAmount);
        c.setRefundBank(me.getRefundBank());
        c.setRefundAccount(me.getRefundAccount());
        c.setRefundHolder(me.getRefundHolder());
        c.setReturnFee(0L);
        return c;
    }

    /** 상세 화면용: 신청서 + 반품 가능 기한/가능 여부 계산 */
    private void decorate(Order o) {
        List<OrderClaim> claims = orderMapper.selectClaims(o.getOrderId());
        for (OrderClaim c : claims) {
            c.setImages(orderMapper.selectClaimImages(c.getClaimId()));
            List<OrderItem> its = new ArrayList<OrderItem>();
            for (OrderItem it : o.getItems()) {
                if (c.getClaimId().equals(it.getClaimId())) {
                    its.add(it);
                }
            }
            c.setItems(its);
        }
        o.setClaims(claims);
        o.setReturnable(false);
        if (o.getDeliveredDt() != null) {
            LocalDateTime deadline = LocalDateTime.parse(o.getDeliveredDt(), DT).plusDays(returnDays);
            o.setReturnDeadline(deadline.format(DT));
            o.setReturnable(DELIVERED.equals(o.getOrderStatus()) && !"Y".equals(o.getPurchaseConfirmYn())
                    && hasNormalItem(o) && !LocalDateTime.now().isAfter(deadline));
        }
    }

    /** 아직 반품하지 않은(정상) 상품이 있는지 */
    private boolean hasNormalItem(Order o) {
        for (OrderItem it : o.getItems()) {
            if (ITEM_NORMAL.equals(it.getItemStatus())) {
                return true;
            }
        }
        return false;
    }

    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private void fill(List<Order> orders) {
        if (orders.isEmpty()) {
            return;
        }
        List<Long> ids = new ArrayList<Long>();
        for (Order o : orders) {
            ids.add(o.getOrderId());
        }
        Map<Long, List<OrderItem>> byOrder = new HashMap<Long, List<OrderItem>>();
        for (OrderItem it : orderMapper.selectItems(ids)) {
            List<OrderItem> l = byOrder.get(it.getOrderId());
            if (l == null) {
                l = new ArrayList<OrderItem>();
                byOrder.put(it.getOrderId(), l);
            }
            l.add(it);
        }
        for (Order o : orders) {
            List<OrderItem> l = byOrder.get(o.getOrderId());
            o.setItems(l == null ? new ArrayList<OrderItem>() : l);
            summarize(o);
        }
    }

    private void summarize(Order o) {
        int n = o.getItemCount() == null ? 0 : o.getItemCount();
        o.setProductSummary((o.getFirstName() == null ? "" : o.getFirstName()) + (n > 1 ? " 외 " + (n - 1) + "건" : ""));
    }

    private String date(String s) {
        return s != null && s.matches("^\\d{4}-\\d{2}-\\d{2}$") ? s : null;
    }

}
