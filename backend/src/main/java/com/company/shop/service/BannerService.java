package com.company.shop.service;

import com.company.shop.common.BizException;
import com.company.shop.common.Valid;
import com.company.shop.domain.Banner;
import com.company.shop.mapper.BannerMapper;
import com.company.shop.mapper.SettingMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 메인 화면 맨 위 배너(관리자가 올리는 이미지) 관리 */
@Service
public class BannerService {
    public static final int MAX = 10;                       // 등록할 수 있는 배너 최대 개수
    private static final String KEY_SECONDS = "banner_seconds";
    private static final int DEFAULT_SECONDS = 4;

    private final BannerMapper mapper;
    private final SettingMapper settingMapper;

    public BannerService(BannerMapper mapper, SettingMapper settingMapper) {
        this.mapper = mapper;
        this.settingMapper = settingMapper;
    }

    /** 쇼핑몰 메인에 보여줄 배너: 사용(Y)인 것만, 순서대로 */
    public List<Banner> publicList() {
        return mapper.selectActive();
    }

    /** 자동으로 넘어가는 간격(초) */
    public int seconds() {
        String v = settingMapper.get(KEY_SECONDS);
        try {
            int s = v == null ? DEFAULT_SECONDS : Integer.parseInt(v.trim());
            return Math.min(20, Math.max(3, s));
        } catch (NumberFormatException e) {
            return DEFAULT_SECONDS;
        }
    }

    public Map<String, Object> adminList() {
        Map<String, Object> r = new LinkedHashMap<String, Object>();
        r.put("list", mapper.selectAll());
        r.put("seconds", seconds());
        r.put("max", MAX);
        return r;
    }

    @Transactional
    public void create(Banner in) {
        if (mapper.count() >= MAX) {
            throw new BizException("배너는 최대 " + MAX + "개까지 등록할 수 있습니다.");
        }
        Banner b = clean(in);
        b.setSortNo(mapper.maxSort() + 1);   // 맨 뒤에 추가
        mapper.insert(b);
    }

    @Transactional
    public void update(Long id, Banner in) {
        if (id == null || mapper.selectById(id) == null) {
            throw new BizException("배너를 찾을 수 없습니다.");
        }
        Banner b = clean(in);
        b.setBannerId(id);
        mapper.update(b);
    }

    @Transactional
    public void delete(Long id) {
        mapper.delete(id);   // 올렸던 이미지 파일은 uploads 폴더에 그대로 남습니다(필요하면 직접 정리)
    }

    /** 화면에서 정한 순서대로 ids 를 받아 순서 번호를 다시 매김 */
    @Transactional
    public void reorder(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BizException("순서를 변경할 배너가 없습니다.");
        }
        int n = 1;
        for (Long id : ids) {
            mapper.updateSort(id, n++);
        }
    }

    public void setSeconds(Integer seconds) {
        if (seconds == null || seconds < 3 || seconds > 20) {
            throw new BizException("자동 전환 시간은 3~20초로 입력하세요.");
        }
        settingMapper.put(KEY_SECONDS, String.valueOf(seconds));
    }

    private Banner clean(Banner in) {
        Banner b = new Banner();
        String img = Valid.imagePath(in.getImagePath());
        if (img == null) {
            throw new BizException("배너 이미지를 올려주세요.");
        }
        b.setImagePath(img);
        b.setTitle(Valid.optional(in.getTitle(), "배너 문구", 100));
        b.setLinkUrl(link(in.getLinkUrl()));
        b.setActiveYn("N".equals(in.getActiveYn()) ? "N" : "Y");
        return b;
    }

    /** 사이트 안 주소(/products/1) 또는 http(s) 주소만 허용 (javascript: 같은 주소 차단) */
    private String link(String v) {
        String s = Valid.optional(v, "링크", 300);
        if (s == null) {
            return null;
        }
        boolean inside = s.startsWith("/") && !s.startsWith("//");
        if (!inside && !s.startsWith("https://") && !s.startsWith("http://")) {
            throw new BizException("링크는 /products/1 처럼 / 로 시작하거나 https:// 로 시작해야 합니다.");
        }
        return s;
    }
}
