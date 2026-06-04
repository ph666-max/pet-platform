package com.pet.module.product.service;

import com.pet.common.vo.PageVO;
import com.pet.module.product.dto.ProductDTO;
import com.pet.module.product.vo.ProductSalesRankVO;
import com.pet.module.product.vo.ProductVO;

import java.util.List;

public interface ProductService {

    PageVO<ProductVO> getPage(int page, int size, String name, Long categoryId, java.util.List<Long> categoryIds, String brand,
                              Integer status, java.math.BigDecimal minPrice, java.math.BigDecimal maxPrice,
                              String sort);

    ProductVO getDetail(Long id);

    void create(ProductDTO dto);

    void update(Long id, ProductDTO dto);

    void delete(Long id);

    void shelve(Long id, int status);

    /** 销量排行（管理后台/运营大屏） */
    List<ProductSalesRankVO> getSalesRanking(int limit);
}
