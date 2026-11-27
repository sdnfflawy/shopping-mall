package com.company.shop.common;

import java.util.List;

public class PageResult<T> {
    
    private List<T> list;
    private long total;
    private int page;
    private int size;

    public static <T> PageResult<T> of(List<T> list, long total, int page, int size) {
        PageResult<T> r = new PageResult<T>();
        r.list = list;
        r.total = total;
        r.page = page;
        r.size = size;
        return r;
    }

    public List<T> getList() { return list; }
    public long getTotal() { return total; }
    public int getPage() { return page; }
    public int getSize() { return size; }

}