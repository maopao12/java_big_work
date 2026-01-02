package com.example.javabigwork;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

public class PageTable {
    public Pageable getPageable(String pi, String ps) {
        pi=pi==null?"1":pi;
        ps=ps==null?"8":ps;
        int pageIndex=Integer.parseInt(pi)-1;
        int pageSize=Integer.parseInt(ps);
        Pageable pageable= PageRequest.of(pageIndex,pageSize);
        return pageable;
    }
}
