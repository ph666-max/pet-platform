package com.pet.module.store.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pet.module.store.entity.Role;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface RoleMapper extends BaseMapper<Role> {

    @Select("SELECT r.* FROM roles r INNER JOIN user_roles ur ON r.id = ur.role_id WHERE ur.user_id = #{adminId} AND r.is_deleted = 0")
    List<Role> findByAdminId(@Param("adminId") Long adminId);

    @Insert("INSERT INTO user_roles (user_id, role_id) VALUES (#{adminId}, #{roleId})")
    int insertAdminRole(@Param("adminId") Long adminId, @Param("roleId") Long roleId);

    @Delete("DELETE FROM user_roles WHERE user_id = #{adminId} AND role_id = #{roleId}")
    int deleteAdminRole(@Param("adminId") Long adminId, @Param("roleId") Long roleId);

    @Delete("DELETE FROM user_roles WHERE user_id = #{adminId}")
    int deleteAllAdminRoles(@Param("adminId") Long adminId);
}
