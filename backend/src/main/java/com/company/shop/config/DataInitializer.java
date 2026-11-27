package com.company.shop.config;

import com.company.shop.domain.Member;
import com.company.shop.domain.Notice;
import com.company.shop.domain.Product;
import com.company.shop.mapper.MemberMapper;
import com.company.shop.mapper.NoticeMapper;
import com.company.shop.mapper.ProductMapper;
import com.company.shop.service.ProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** 기동 시: 관리자 계정이 없으면 만들고, (옵션) 비어 있으면 샘플 데이터를 넣습니다. */
@Component
public class DataInitializer implements CommandLineRunner {
    
    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final MemberMapper memberMapper;
    private final ProductMapper productMapper;
    private final NoticeMapper noticeMapper;
    private final ProductService productService;
    private final PasswordEncoder encoder;

    @Value("${shop.admin.id}") private String adminId;
    @Value("${shop.admin.password}") private String adminPassword;
    @Value("${shop.admin.name}") private String adminName;
    @Value("${shop.seed-sample-data:false}") private boolean seed;
    @Value("${spring.datasource.url}") private String dbUrl;
    @Value("${spring.profiles.active:}") private String profiles;

    public DataInitializer(MemberMapper memberMapper, ProductMapper productMapper, NoticeMapper noticeMapper,
                           ProductService productService, PasswordEncoder encoder) {
        this.memberMapper = memberMapper;
        this.productMapper = productMapper;
        this.noticeMapper = noticeMapper;
        this.productService = productService;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        // 어떤 DB에 붙었는지 한 줄로 보여줍니다 (운영 DB에 실수로 붙는 일을 막기 위해). 비밀번호는 출력하지 않음
        log.info("==== DB 접속 대상: {}  (프로파일: {}) ====", dbUrl.replaceAll("\\?.*$", ""), profiles);

        if (memberMapper.selectById(adminId) == null) {
            if (adminPassword == null || adminPassword.length() < 8) {
                log.warn("관리자 계정('{}')이 없습니다. 환경변수 ADMIN_PASSWORD(8자 이상) 또는 설정 shop.admin.password 를 지정한 뒤 다시 기동하세요.", adminId);
            } else {
                createAdmin();
            }
        }
        if (!seed) {
            return;
        }
        seedSamples();
    }

    private void createAdmin() {
        Member a = new Member();
        a.setMemberId(adminId);
        a.setPassword(encoder.encode(adminPassword));
        a.setName(adminName);
        a.setRole("ADMIN");
        a.setStatus("ACTIVE");
        memberMapper.insert(a);
        log.info("관리자 계정 생성: {}", adminId);
    }

    private void seedSamples() {
        if (memberMapper.selectById("user01") == null) {
            Member u = new Member();
            u.setMemberId("user01");
            u.setPassword(encoder.encode("user1234"));
            u.setName("홍길동");
            u.setCarrier("01");
            u.setPhone("010-7777-7777");
            u.setEmail("example@naver.com");
            u.setZip("08381");
            u.setAddr("서울 구로구 디지털로27길 24 벽산디지털밸리1차");
            u.setAddrDetail("701-2호");
            u.setRole("USER");
            u.setStatus("ACTIVE");
            memberMapper.insert(u);
            log.info("테스트 회원 생성: user01 / user1234");
        }
        if (productMapper.countAll() == 0) {   // 삭제(DELETED) 상품만 있어도 샘플을 다시 만들지 않음
            sample("산양유", 154000L, 154000L);
            sample("산양치즈", 154000L, 154000L);
            log.info("샘플 상품 2개 생성");
        }
        if (noticeMapper.count() == 0) {
            notice("배송 안내", "주문 후 입금이 확인되면 영업일 기준 2~3일 내에 발송됩니다.");
            notice("추석 배송 안내", "추석 연휴 기간에는 택배 접수가 지연될 수 있습니다. 미리 주문해 주세요.");
            Notice n = new Notice();
            n.setTitle("흑염소진액 효능");
            n.setContent("노화방지 및 시력강화\n칼슘과 철분이 풍부하게 들어있어 치아와 뼈를 튼튼하게 하고 비타민이 풍부하여 "
                    + "노화방지에도 도움이 됩니다. 비타민A는 눈건강에 좋으며, 골다공증 예방에도 좋습니다.");
            noticeMapper.insert(n);
            noticeMapper.setFeatured(n.getNoticeId(), "Y");
            log.info("샘플 공지 3개 생성");
        }
    }

    private void sample(String name, long price, long consumerPrice) {
        Product p = new Product();
        p.setName(name);
        p.setPrice(price);
        p.setConsumerPrice(consumerPrice);
        p.setStatus(ProductService.ON);
        p.setDescription("<h3>" + name + "</h3><p>샘플 상품입니다. 관리자 화면 > 상품에서 이미지와 상세설명을 수정하세요.</p>");
        productService.create(p);
    }

    private void notice(String title, String content) {
        Notice n = new Notice();
        n.setTitle(title);
        n.setContent(content);
        noticeMapper.insert(n);
    }

}