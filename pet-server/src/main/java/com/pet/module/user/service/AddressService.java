package com.pet.module.user.service;

import com.pet.module.user.dto.AddressDTO;
import com.pet.module.user.entity.Address;

import java.util.List;

public interface AddressService {

    /**
     * 获取用户地址列表
     */
    List<Address> getUserAddresses(Long userId);

    /**
     * 新增地址
     */
    Address createAddress(Long userId, AddressDTO dto);

    /**
     * 更新地址
     */
    void updateAddress(Long userId, Long addressId, AddressDTO dto);

    /**
     * 删除地址
     */
    void deleteAddress(Long userId, Long addressId);

    /**
     * 设为默认地址
     */
    void setDefault(Long userId, Long addressId);
}
