package com.pet.module.user.controller;

import com.pet.common.vo.Result;
import com.pet.module.user.dto.AddressDTO;
import com.pet.module.user.entity.Address;
import com.pet.module.user.service.AddressService;
import com.pet.module.user.service.UserService;
import com.pet.module.user.vo.AddressVO;
import com.pet.module.user.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Tag(name = "用户接口")
@RestController
@RequestMapping("/v1")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final AddressService addressService;

    @Operation(summary = "获取当前用户信息")
    @GetMapping("/users/me")
    public Result<UserVO> getCurrentUser(@RequestAttribute("userId") Long userId) {
        return Result.ok(userService.getCurrentUser(userId));
    }

    @Operation(summary = "更新个人信息")
    @PutMapping("/users/me")
    public Result<Void> updateCurrentUser(@RequestAttribute("userId") Long userId, @RequestBody UserVO vo) {
        userService.updateCurrentUser(userId, vo);
        return Result.ok();
    }

    @Operation(summary = "地址列表")
    @GetMapping("/addresses")
    public Result<List<AddressVO>> getAddresses(@RequestAttribute("userId") Long userId) {
        List<Address> addresses = addressService.getUserAddresses(userId);
        List<AddressVO> vos = addresses.stream().map(this::toAddressVO).collect(Collectors.toList());
        return Result.ok(vos);
    }

    private AddressVO toAddressVO(Address address) {
        AddressVO vo = new AddressVO();
        BeanUtils.copyProperties(address, vo);
        return vo;
    }

    @Operation(summary = "新增地址")
    @PostMapping("/addresses")
    public Result<AddressVO> createAddress(@RequestAttribute("userId") Long userId, @Valid @RequestBody AddressDTO dto) {
        Address address = addressService.createAddress(userId, dto);
        return Result.ok(toAddressVO(address));
    }

    @Operation(summary = "更新地址")
    @PutMapping("/addresses/{id}")
    public Result<Void> updateAddress(@RequestAttribute("userId") Long userId, @PathVariable Long id, @Valid @RequestBody AddressDTO dto) {
        addressService.updateAddress(userId, id, dto);
        return Result.ok();
    }

    @Operation(summary = "删除地址")
    @DeleteMapping("/addresses/{id}")
    public Result<Void> deleteAddress(@RequestAttribute("userId") Long userId, @PathVariable Long id) {
        addressService.deleteAddress(userId, id);
        return Result.ok();
    }

    @Operation(summary = "设为默认地址")
    @PutMapping("/addresses/{id}/default")
    public Result<Void> setDefaultAddress(@RequestAttribute("userId") Long userId, @PathVariable Long id) {
        addressService.setDefault(userId, id);
        return Result.ok();
    }
}
