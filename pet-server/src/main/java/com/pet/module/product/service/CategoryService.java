package com.pet.module.product.service;

import com.pet.module.product.dto.CategoryDTO;
import com.pet.module.product.vo.CategoryVO;

import java.util.List;

public interface CategoryService {

    List<CategoryVO> getTree();

    void create(CategoryDTO dto);

    void update(Long id, CategoryDTO dto);

    void delete(Long id);
}
