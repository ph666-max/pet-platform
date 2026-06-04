package com.pet.module.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pet.common.exception.BizException;
import com.pet.common.exception.ErrorCode;
import com.pet.common.util.JwtUtil;
import com.pet.common.util.SnowflakeIdUtil;
import com.pet.module.store.service.EmployeeService;
import com.pet.module.store.service.RoleService;
import com.pet.module.store.service.StoreService;
import com.pet.module.user.dto.AuthDTO;
import com.pet.module.user.dto.RegisterDTO;
import com.pet.module.user.entity.User;
import com.pet.module.user.entity.UserRole;
import com.pet.module.user.mapper.UserMapper;
import com.pet.module.user.mapper.UserRoleMapper;
import com.pet.module.user.service.AuthService;
import com.pet.module.user.vo.AuthVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final UserRoleMapper userRoleMapper;
    private final EmployeeService employeeService;
    private final StoreService storeService;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    private String resolveRole(Long userId) {
        if (employeeService.existsByUserId(userId)) return "employee";

        Long adminCount = userRoleMapper.selectCount(
                new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, userId)
                        .eq(UserRole::getRoleId, 1L) // roleId=1 = super_admin
        );
        if (adminCount > 0) return "admin";

        return "user";
    }

    @Override
    @Transactional
    public AuthVO register(RegisterDTO dto) {
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getUsername, dto.getUsername())
        );
        if (count > 0) {
            throw new BizException(ErrorCode.USER_ALREADY_EXISTS);
        }

        User user = new User();
        user.setId(SnowflakeIdUtil.nextId());
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(dto.getNickname() != null ? dto.getNickname() : dto.getUsername());
        user.setStatus(1);
        user.setIsDeleted(0);
        userMapper.insert(user);

        UserRole userRole = new UserRole();
        userRole.setUserId(user.getId());
        userRole.setRoleId(3L);
        userRoleMapper.insert(userRole);

        String token = jwtUtil.generateToken(user.getId(), user.getUsername(),
                Map.of("role", "user"));

        // 从数据库读取权限（user 角色 roleId=3，权限为空列表）
        List<String> permissions = roleService.getPermissionsByAdminId(user.getId());

        return AuthVO.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .token(token)
                .role("user")
                .permissions(permissions)
                .build();
    }

    @Override
    public AuthVO login(AuthDTO dto) {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, dto.getUsername())
        );
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }

        if (user.getIsDeleted() == 1) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }
        if (user.getStatus() == 0) {
            throw new BizException(ErrorCode.USER_DISABLED);
        }

        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BizException(ErrorCode.USER_PASSWORD_ERROR);
        }

        String role = resolveRole(user.getId());
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(),
                Map.of("role", role));

        // 从数据库读取权限（统一权限源）
        List<String> permissions = roleService.getPermissionsByAdminId(user.getId());

        AuthVO.AuthVOBuilder builder = AuthVO.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .phone(user.getPhone())
                .token(token)
                .role(role)
                .permissions(permissions);

        if ("employee".equals(role)) {
            com.pet.module.store.vo.EmployeeVO emp = employeeService.getByUserId(user.getId());
            if (emp != null) {
                builder.storeId(emp.getStoreId()).employeeId(emp.getId()).employeeNo(emp.getEmployeeNo())
                        .qualification(emp.getQualification()).workStatus(emp.getWorkStatus());
                String storeName = storeService.getNameById(emp.getStoreId());
                builder.storeName(storeName);
            }
        }

        return builder.build();
    }
}
