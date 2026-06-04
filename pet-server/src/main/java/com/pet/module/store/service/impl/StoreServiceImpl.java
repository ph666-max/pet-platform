package com.pet.module.store.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pet.common.exception.BizException;
import com.pet.common.exception.ErrorCode;
import com.pet.common.util.SnowflakeIdUtil;
import com.pet.module.store.dto.StoreDTO;
import com.pet.module.store.entity.Store;
import com.pet.module.store.mapper.StoreMapper;
import com.pet.module.store.service.StoreService;
import com.pet.module.store.vo.StoreVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StoreServiceImpl implements StoreService {

    private final StoreMapper storeMapper;

    @Override
    public StoreVO create(StoreDTO dto) {
        Store store = new Store();
        store.setId(SnowflakeIdUtil.nextId());
        store.setName(dto.getName());
        store.setAddress(dto.getAddress());
        store.setPhone(dto.getPhone());
        store.setLongitude(dto.getLongitude());
        store.setLatitude(dto.getLatitude());
        store.setBusinessHours(dto.getBusinessHours());
        store.setLogo(dto.getLogo());
        store.setDescription(dto.getDescription());
        store.setAnnouncement(dto.getAnnouncement());
        store.setStatus(1);
        storeMapper.insert(store);
        return toVO(store);
    }

    @Override
    public StoreVO update(Long storeId, StoreDTO dto) {
        Store store = storeMapper.selectById(storeId);
        if (store == null) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        store.setName(dto.getName());
        store.setAddress(dto.getAddress());
        store.setPhone(dto.getPhone());
        store.setLongitude(dto.getLongitude());
        store.setLatitude(dto.getLatitude());
        store.setBusinessHours(dto.getBusinessHours());
        store.setLogo(dto.getLogo());
        store.setDescription(dto.getDescription());
        store.setAnnouncement(dto.getAnnouncement());
        storeMapper.updateById(store);
        return toVO(store);
    }

    @Override
    public StoreVO getById(Long storeId) {
        Store store = storeMapper.selectById(storeId);
        if (store == null) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        return toVO(store);
    }

    @Override
    public List<StoreVO> getList() {
        List<Store> stores = storeMapper.selectList(
                new LambdaQueryWrapper<Store>().orderByDesc(Store::getCreateTime)
        );
        return stores.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public void enable(Long storeId) {
        Store store = storeMapper.selectById(storeId);
        if (store == null) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        store.setStatus(1);
        storeMapper.updateById(store);
    }

    @Override
    public void disable(Long storeId) {
        Store store = storeMapper.selectById(storeId);
        if (store == null) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        store.setStatus(0);
        storeMapper.updateById(store);
    }

    @Override
    public String getNameById(Long storeId) {
        Store store = storeMapper.selectById(storeId);
        return store != null ? store.getName() : null;
    }

    private StoreVO toVO(Store store) {
        StoreVO vo = new StoreVO();
        vo.setId(store.getId());
        vo.setName(store.getName());
        vo.setAddress(store.getAddress());
        vo.setPhone(store.getPhone());
        vo.setLongitude(store.getLongitude());
        vo.setLatitude(store.getLatitude());
        vo.setBusinessHours(store.getBusinessHours());
        vo.setLogo(store.getLogo());
        vo.setDescription(store.getDescription());
        vo.setAnnouncement(store.getAnnouncement());
        vo.setStatus(store.getStatus());
        vo.setCreateTime(store.getCreateTime());
        return vo;
    }
}
