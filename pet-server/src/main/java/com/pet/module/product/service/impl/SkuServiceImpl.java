package com.pet.module.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.pet.common.exception.BizException;
import com.pet.common.exception.ErrorCode;
import com.pet.module.product.entity.Sku;
import com.pet.module.product.mapper.SkuMapper;
import com.pet.module.product.service.SkuService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.scripting.support.ResourceScriptSource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import java.util.Collections;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SkuServiceImpl implements SkuService {

    private final SkuMapper skuMapper;
    private final StringRedisTemplate redisTemplate;

    private DefaultRedisScript<Long> deductScript;
    private DefaultRedisScript<Long> rollbackScript;

    @PostConstruct
    public void init() {
        deductScript = new DefaultRedisScript<>();
        deductScript.setScriptSource(new ResourceScriptSource(new ClassPathResource("lua/stock_deduct.lua")));
        deductScript.setResultType(Long.class);

        rollbackScript = new DefaultRedisScript<>();
        rollbackScript.setScriptSource(new ResourceScriptSource(new ClassPathResource("lua/stock_rollback.lua")));
        rollbackScript.setResultType(Long.class);
    }

    @Override
    @Transactional
    public void deductStock(Long skuId, Integer quantity) {
        String key = "stock:" + skuId;

        // 1. Lua 原子扣减
        Long result = redisTemplate.execute(deductScript, Collections.singletonList(key), String.valueOf(quantity));
        if (result == null || result < 0) {
            // FIXED by Claude: 使用专用错误码 STOCK_NOT_ENOUGH 替代通用 BAD_REQUEST
            throw new BizException(ErrorCode.STOCK_NOT_ENOUGH);
        }

        // 2. DB 兜底扣减
        try {
            int rows = skuMapper.update(null,
                    new LambdaUpdateWrapper<Sku>()
                            .eq(Sku::getId, skuId)
                            .ge(Sku::getStock, quantity)
                            .setSql("stock = stock - " + quantity)
            );
            if (rows == 0) {
                // DB 扣减失败，回滚 Redis
                redisTemplate.execute(rollbackScript, Collections.singletonList(key), String.valueOf(quantity));
                // FIXED by Claude: 使用专用错误码
                throw new BizException(ErrorCode.STOCK_NOT_ENOUGH);
            }
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            // 其他异常，回滚 Redis
            redisTemplate.execute(rollbackScript, Collections.singletonList(key), String.valueOf(quantity));
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "库存扣减失败");
        }
    }

    @Override
    @Transactional
    public void rollbackStock(Long skuId, Integer quantity) {
        String key = "stock:" + skuId;
        // Lua 原子回滚
        redisTemplate.execute(rollbackScript, Collections.singletonList(key), String.valueOf(quantity));
        // DB 回滚
        skuMapper.update(null,
                new LambdaUpdateWrapper<Sku>()
                        .eq(Sku::getId, skuId)
                        .setSql("stock = stock + " + quantity)
        );
    }

    @Override
    @Transactional
    public void batchDeduct(Map<Long, Integer> skuQuantities) {
        // 全部成功或全部回滚
        java.util.List<Long> deductedSkuIds = new java.util.ArrayList<>();
        try {
            for (Map.Entry<Long, Integer> entry : skuQuantities.entrySet()) {
                deductStock(entry.getKey(), entry.getValue());
                deductedSkuIds.add(entry.getKey());
            }
        } catch (Exception e) {
            // 回滚已扣减的
            for (Long skuId : deductedSkuIds) {
                rollbackStock(skuId, skuQuantities.get(skuId));
            }
            throw e;
        }
    }
}
