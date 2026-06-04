package com.pet.module.store.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pet.common.exception.BizException;
import com.pet.common.util.SnowflakeIdUtil;
import com.pet.module.store.dto.RoleCreateDTO;
import com.pet.module.store.entity.Role;
import com.pet.module.store.mapper.RoleMapper;
import com.pet.module.store.service.RoleService;
import com.pet.module.store.vo.RoleVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RoleMapper roleMapper;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public RoleVO create(RoleCreateDTO dto) {
        Role role = new Role();
        role.setId(SnowflakeIdUtil.nextId());
        role.setName(dto.getName());
        role.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        try {
            role.setPermissions(objectMapper.writeValueAsString(dto.getPermissions()));
        } catch (JsonProcessingException e) {
            throw new BizException("权限数据格式错误");
        }
        roleMapper.insert(role);
        return toVO(role);
    }

    @Override
    @Transactional
    public RoleVO update(Long id, RoleCreateDTO dto) {
        Role role = roleMapper.selectById(id);
        if (role == null) {
            throw new BizException("角色不存在");
        }
        role.setName(dto.getName());
        if (dto.getStatus() != null) {
            role.setStatus(dto.getStatus());
        }
        try {
            role.setPermissions(objectMapper.writeValueAsString(dto.getPermissions()));
        } catch (JsonProcessingException e) {
            throw new BizException("权限数据格式错误");
        }
        roleMapper.updateById(role);
        return toVO(role);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        roleMapper.deleteById(id);
    }

    @Override
    public List<RoleVO> getAll() {
        return roleMapper.selectList(null).stream()
                .map(this::toVO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void assignRole(Long adminId, Long roleId) {
        // 幂等：重复分配不报错（INSERT IGNORE）
        try {
            roleMapper.insertAdminRole(adminId, roleId);
        } catch (Exception ignored) {
        }
    }

    @Override
    @Transactional
    public void revokeRole(Long adminId, Long roleId) {
        roleMapper.deleteAdminRole(adminId, roleId);
    }

    // ⚠️ 如果未来加 @Cacheable，需注意：register() 在同一事务内先 INSERT user_roles 再调此方法，
    // MySQL REPEATABLE READ 保证事务内可读自己写入的数据，但缓存可能返回旧值。
    // 建议使用 @CacheEvict 或在事务提交后再填充缓存。
    @Override
    public List<String> getPermissionsByAdminId(Long adminId) {
        List<Role> roles = roleMapper.findByAdminId(adminId);
        List<String> allPerms = new ArrayList<>();
        for (Role role : roles) {
            if (role.getStatus() != null && role.getStatus() == 0) continue;
            try {
                List<String> perms = objectMapper.readValue(role.getPermissions(),
                        objectMapper.getTypeFactory().constructCollectionType(List.class, String.class));
                if (perms != null) allPerms.addAll(perms);
            } catch (Exception e) {
                log.error("角色权限JSON解析失败, roleId={}, permissions={}", role.getId(), role.getPermissions(), e);
                throw new BizException(500, "系统权限配置异常，请联系管理员");
            }
        }
        return allPerms;
    }

    private RoleVO toVO(Role role) {
        RoleVO vo = new RoleVO();
        vo.setId(role.getId());
        vo.setName(role.getName());
        vo.setStatus(role.getStatus());
        vo.setCreateTime(role.getCreateTime());
        try {
            vo.setPermissions(objectMapper.readValue(role.getPermissions(),
                    objectMapper.getTypeFactory().constructCollectionType(List.class, String.class)));
        } catch (Exception e) {
            vo.setPermissions(Collections.emptyList());
        }
        return vo;
    }
}
