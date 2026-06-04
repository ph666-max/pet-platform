package com.pet.module.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pet.common.exception.BizException;
import com.pet.common.exception.ErrorCode;
import com.pet.common.util.SnowflakeIdUtil;
import com.pet.common.vo.PageVO;
import com.pet.module.product.dto.LivePetDTO;
import com.pet.module.product.entity.LivePet;
import com.pet.module.product.entity.Product;
import com.pet.module.product.mapper.LivePetMapper;
import com.pet.module.product.mapper.ProductMapper;
import com.pet.module.product.service.LivePetService;
import com.pet.module.product.vo.LivePetVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LivePetServiceImpl implements LivePetService {

    private final LivePetMapper livePetMapper;
    private final ProductMapper productMapper;
    private final ObjectMapper objectMapper;

    @Override
    public PageVO<LivePetVO> getPage(int page, int size, String name, Long storeId, String species) {
        LambdaQueryWrapper<LivePet> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(name)) {
            wrapper.like(LivePet::getName, name);
        }
        if (storeId != null) {
            wrapper.eq(LivePet::getStoreId, storeId);
        }
        if (StringUtils.hasText(species)) {
            wrapper.like(LivePet::getSpecies, species);
        }
        wrapper.orderByDesc(LivePet::getCreateTime);

        Page<LivePet> result = livePetMapper.selectPage(new Page<>(page, size), wrapper);
        List<LivePetVO> voList = result.getRecords().stream().map(this::toVO).collect(Collectors.toList());
        return new PageVO<>(voList, result.getTotal(), page, size);
    }

    @Override
    public LivePetVO getDetail(Long id) {
        LivePet livePet = livePetMapper.selectById(id);
        if (livePet == null) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        return toVO(livePet);
    }

    @Override
    @Transactional
    public void create(LivePetDTO dto) {
        LivePet livePet = new LivePet();
        BeanUtils.copyProperties(dto, livePet, "vaccineHistory");
        if (dto.getVaccineHistory() != null) {
            try {
                livePet.setVaccineHistory(objectMapper.writeValueAsString(dto.getVaccineHistory()));
            } catch (JsonProcessingException e) {
                throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "疫苗数据格式错误");
            }
        }

        // 如果没有关联商品，自动创建一个商品记录
        if (livePet.getProductId() == null) {
            Product product = new Product();
            product.setId(SnowflakeIdUtil.nextId());
            product.setCategoryId(0L); // 活体分类，后续可配置
            product.setName(dto.getName());
            product.setMainImage(dto.getBloodlineCert() != null ? dto.getBloodlineCert() : "");
            product.setPrice(java.math.BigDecimal.ZERO);
            product.setStock(1);
            product.setStatus(1);
            productMapper.insert(product);
            livePet.setProductId(product.getId());
        }

        if (livePet.getStatus() == null) {
            livePet.setStatus(1);
        }
        livePetMapper.insert(livePet);
    }

    @Override
    @Transactional
    public void update(Long id, LivePetDTO dto) {
        LivePet livePet = livePetMapper.selectById(id);
        if (livePet == null) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        BeanUtils.copyProperties(dto, livePet, "id", "productId", "createTime", "vaccineHistory");
        if (dto.getVaccineHistory() != null) {
            try {
                livePet.setVaccineHistory(objectMapper.writeValueAsString(dto.getVaccineHistory()));
            } catch (JsonProcessingException e) {
                throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "疫苗数据格式错误");
            }
        }
        livePetMapper.updateById(livePet);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        livePetMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void shelve(Long id, int status) {
        LivePet livePet = livePetMapper.selectById(id);
        if (livePet == null) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        livePet.setStatus(status);
        livePetMapper.updateById(livePet);
    }

    private LivePetVO toVO(LivePet lp) {
        LivePetVO vo = new LivePetVO();
        BeanUtils.copyProperties(lp, vo);
        return vo;
    }
}
