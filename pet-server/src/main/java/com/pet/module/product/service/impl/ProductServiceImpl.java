package com.pet.module.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pet.common.exception.BizException;
import com.pet.common.exception.ErrorCode;
import com.pet.common.vo.PageVO;
import com.pet.module.product.dto.ProductDTO;
import com.pet.module.product.entity.Category;
import com.pet.module.product.entity.Product;
import com.pet.module.product.entity.Sku;
import com.pet.module.product.mapper.CategoryMapper;
import com.pet.module.product.mapper.ProductMapper;
import com.pet.module.product.mapper.SkuMapper;
import com.pet.module.product.service.ProductService;
import com.pet.module.product.vo.ProductSalesRankVO;
import com.pet.module.product.vo.ProductVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductMapper productMapper;
    private final SkuMapper skuMapper;
    private final CategoryMapper categoryMapper;
    private final ObjectMapper objectMapper;

    @Override
    public PageVO<ProductVO> getPage(int page, int size, String name, Long categoryId, java.util.List<Long> categoryIds, String brand,
                                     Integer status, java.math.BigDecimal minPrice, java.math.BigDecimal maxPrice,
                                     String sort) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(name)) {
            wrapper.like(Product::getName, name);
        }
        if (categoryIds != null && !categoryIds.isEmpty()) {
            wrapper.in(Product::getCategoryId, categoryIds);
        } else if (categoryId != null) {
            wrapper.eq(Product::getCategoryId, categoryId);
        }
        if (StringUtils.hasText(brand)) {
            wrapper.like(Product::getBrand, brand);
        }
        if (status != null) {
            wrapper.eq(Product::getStatus, status);
        }
        if (minPrice != null) {
            wrapper.ge(Product::getPrice, minPrice);
        }
        if (maxPrice != null) {
            wrapper.le(Product::getPrice, maxPrice);
        }

        // 排序
        if ("price_asc".equals(sort)) {
            wrapper.orderByAsc(Product::getPrice);
        } else if ("price_desc".equals(sort)) {
            wrapper.orderByDesc(Product::getPrice);
        } else if ("sales_desc".equals(sort)) {
            wrapper.orderByDesc(Product::getSales);
        } else {
            wrapper.orderByDesc(Product::getCreateTime);
        }

        Page<Product> result = productMapper.selectPage(new Page<>(page, size), wrapper);
        List<ProductVO> voList = result.getRecords().stream().map(p -> {
            ProductVO vo = toVO(p);
            vo.setSkus(getSkuVOs(p.getId()));
            return vo;
        }).collect(Collectors.toList());

        return new PageVO<>(voList, result.getTotal(), page, size);
    }

    @Override
    @Cacheable(value = "product", key = "#id", unless = "#result == null")
    public ProductVO getDetail(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BizException(ErrorCode.PRODUCT_NOT_FOUND);
        }
        ProductVO vo = toVO(product);
        vo.setSkus(getSkuVOs(id));
        return vo;
    }

    @Override
    @Transactional
    @CacheEvict(value = "product:salesRank", allEntries = true)
    public void create(ProductDTO dto) {
        Product product = new Product();
        BeanUtils.copyProperties(dto, product, "images", "skus");
        if (dto.getImages() != null) {
            try {
                product.setImages(objectMapper.writeValueAsString(dto.getImages()));
            } catch (JsonProcessingException e) {
                product.setImages("[]");
            }
        }
        product.setSales(0);
        if (product.getStatus() == null) {
            product.setStatus(1);
        }
        productMapper.insert(product);

        saveSkus(product.getId(), dto.getSkus());
    }

    @Override
    @Transactional
    @CacheEvict(value = "product", key = "#id")
    public void update(Long id, ProductDTO dto) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BizException(ErrorCode.PRODUCT_NOT_FOUND);
        }
        BeanUtils.copyProperties(dto, product, "id", "sales", "createTime", "images", "skus");
        if (dto.getImages() != null) {
            try {
                product.setImages(objectMapper.writeValueAsString(dto.getImages()));
            } catch (JsonProcessingException e) {
                product.setImages("[]");
            }
        }
        productMapper.updateById(product);

        // 删除旧SKU，重新插入
        skuMapper.delete(new LambdaQueryWrapper<Sku>().eq(Sku::getProductId, id));
        saveSkus(id, dto.getSkus());
    }

    @Override
    @Transactional
    @CacheEvict(value = "product", key = "#id")
    public void delete(Long id) {
        productMapper.deleteById(id);
    }

    @Override
    @Transactional
    @Caching(evict = {
        @CacheEvict(value = "product", key = "#id"),
        @CacheEvict(value = "product:salesRank", allEntries = true)
    })
    public void shelve(Long id, int status) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BizException(ErrorCode.PRODUCT_NOT_FOUND);
        }
        product.setStatus(status);
        productMapper.updateById(product);
    }

    @Override
    @Cacheable(value = "product:salesRank", key = "#limit", unless = "#result == null")
    public List<ProductSalesRankVO> getSalesRanking(int limit) {
        List<Product> products = productMapper.selectList(
                new LambdaQueryWrapper<Product>()
                        .gt(Product::getSales, 0)
                        .orderByDesc(Product::getSales)
                        .last("LIMIT " + limit));
        return products.stream().map(p -> {
            ProductSalesRankVO vo = new ProductSalesRankVO();
            vo.setProductId(p.getId());
            vo.setProductName(p.getName());
            vo.setSalesCount(p.getSales());
            vo.setSalesAmount(p.getPrice().multiply(BigDecimal.valueOf(p.getSales())));
            return vo;
        }).collect(Collectors.toList());
    }

    private void saveSkus(Long productId, List<ProductDTO.SkuDTO> skus) {
        if (skus == null || skus.isEmpty()) return;
        for (ProductDTO.SkuDTO dto : skus) {
            Sku entity = new Sku();
            entity.setProductId(productId);
            entity.setSkuCode(dto.getSkuCode());
            entity.setSpecs(dto.getSpecs());
            entity.setPrice(dto.getPrice());
            entity.setStock(dto.getStock());
            skuMapper.insert(entity);
        }
    }

    private List<ProductVO.SkuVO> getSkuVOs(Long productId) {
        List<Sku> skus = skuMapper.selectList(
                new LambdaQueryWrapper<Sku>().eq(Sku::getProductId, productId)
        );
        return skus.stream().map(s -> {
            ProductVO.SkuVO vo = new ProductVO.SkuVO();
            BeanUtils.copyProperties(s, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    private ProductVO toVO(Product p) {
        ProductVO vo = new ProductVO();
        BeanUtils.copyProperties(p, vo);
        Category cat = categoryMapper.selectById(p.getCategoryId());
        if (cat != null) {
            vo.setCategoryName(cat.getName());
        }
        return vo;
    }
}
