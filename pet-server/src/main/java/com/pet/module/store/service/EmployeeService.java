package com.pet.module.store.service;

import com.pet.module.store.dto.EmployeeDTO;
import com.pet.module.store.vo.EmployeeVO;

import java.util.List;

public interface EmployeeService {

    EmployeeVO create(Long storeId, EmployeeDTO dto);

    EmployeeVO update(Long storeId, Long employeeId, EmployeeDTO dto);

    EmployeeVO getById(Long storeId, Long employeeId);

    List<EmployeeVO> getList(Long storeId);

    void updateWorkStatus(Long storeId, Long employeeId, Integer workStatus);

    /** 查询所有员工（管理后台/报表导出） */
    List<EmployeeVO> getAll();

    /** 根据userId查询所属员工（数据权限） */
    EmployeeVO getByUserId(Long userId);

    /** 管理后台按ID查员工（无门店校验） */
    EmployeeVO getByIdAny(Long employeeId);

    /** 判断用户是否为员工（角色判断用） */
    boolean existsByUserId(Long userId);
}
