package com.pet.module.product.service;

import java.util.Map;

public interface SkuService {

    void deductStock(Long skuId, Integer quantity);

    void rollbackStock(Long skuId, Integer quantity);

    void batchDeduct(Map<Long, Integer> skuQuantities);
}
