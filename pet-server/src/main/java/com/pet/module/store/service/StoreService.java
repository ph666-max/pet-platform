package com.pet.module.store.service;

import com.pet.module.store.dto.StoreDTO;
import com.pet.module.store.vo.StoreVO;

import java.util.List;

public interface StoreService {

    StoreVO create(StoreDTO dto);

    StoreVO update(Long storeId, StoreDTO dto);

    StoreVO getById(Long storeId);

    List<StoreVO> getList();

    void enable(Long storeId);

    void disable(Long storeId);

    /** 查询门店名称（不存在返回 null，不抛异常） */
    String getNameById(Long storeId);
}
