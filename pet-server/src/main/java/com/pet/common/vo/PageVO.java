package com.pet.common.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class PageVO<T> implements Serializable {

    private List<T> records;
    private long total;
    private long page;
    private long size;

    public PageVO() {}

    public PageVO(List<T> records, long total, long page, long size) {
        this.records = records;
        this.total = total;
        this.page = page;
        this.size = size;
    }
}
