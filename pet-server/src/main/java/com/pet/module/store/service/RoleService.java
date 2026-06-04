package com.pet.module.store.service;

import com.pet.module.store.dto.RoleCreateDTO;
import com.pet.module.store.vo.RoleVO;

import java.util.List;

public interface RoleService {

    RoleVO create(RoleCreateDTO dto);

    RoleVO update(Long id, RoleCreateDTO dto);

    void delete(Long id);

    List<RoleVO> getAll();

    void assignRole(Long adminId, Long roleId);

    void revokeRole(Long adminId, Long roleId);

    /** 查询管理员的权限编码列表（鉴权用） */
    List<String> getPermissionsByAdminId(Long adminId);
}
