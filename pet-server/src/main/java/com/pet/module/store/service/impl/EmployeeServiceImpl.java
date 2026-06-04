package com.pet.module.store.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pet.common.exception.BizException;
import com.pet.common.exception.ErrorCode;
import com.pet.common.util.SnowflakeIdUtil;
import com.pet.module.store.dto.EmployeeDTO;
import com.pet.module.store.entity.Employee;
import com.pet.module.store.entity.Store;
import com.pet.module.store.mapper.EmployeeMapper;
import com.pet.module.store.mapper.StoreMapper;
import com.pet.module.store.service.EmployeeService;
import com.pet.module.store.vo.EmployeeVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeMapper employeeMapper;
    private final StoreMapper storeMapper;

    @Override
    public EmployeeVO create(Long storeId, EmployeeDTO dto) {
        Store store = storeMapper.selectById(storeId);
        if (store == null) {
            throw new BizException(ErrorCode.NOT_FOUND.getCode(), "门店不存在");
        }
        Employee employee = new Employee();
        employee.setId(SnowflakeIdUtil.nextId());
        employee.setStoreId(storeId);
        employee.setUserId(dto.getUserId());
        employee.setName(dto.getName());
        employee.setPhone(dto.getPhone());
        employee.setQualification(dto.getQualification());
        employee.setWorkStatus(dto.getWorkStatus() != null ? dto.getWorkStatus() : 1);
        employeeMapper.insert(employee);
        return toVO(employee);
    }

    @Override
    public EmployeeVO update(Long storeId, Long employeeId, EmployeeDTO dto) {
        Employee employee = getEmployeeInStore(storeId, employeeId);
        employee.setName(dto.getName());
        employee.setPhone(dto.getPhone());
        employee.setQualification(dto.getQualification());
        if (dto.getWorkStatus() != null) {
            employee.setWorkStatus(dto.getWorkStatus());
        }
        employeeMapper.updateById(employee);
        return toVO(employee);
    }

    @Override
    public EmployeeVO getById(Long storeId, Long employeeId) {
        return toVO(getEmployeeInStore(storeId, employeeId));
    }

    @Override
    public List<EmployeeVO> getList(Long storeId) {
        List<Employee> employees = employeeMapper.selectList(
                new LambdaQueryWrapper<Employee>()
                        .eq(Employee::getStoreId, storeId)
                        .orderByDesc(Employee::getCreateTime)
        );
        return employees.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public void updateWorkStatus(Long storeId, Long employeeId, Integer workStatus) {
        Employee employee = getEmployeeInStore(storeId, employeeId);
        employee.setWorkStatus(workStatus);
        employeeMapper.updateById(employee);
    }

    @Override
    public List<EmployeeVO> getAll() {
        List<Employee> employees = employeeMapper.selectList(
                new LambdaQueryWrapper<Employee>().orderByDesc(Employee::getCreateTime));
        return employees.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public EmployeeVO getByUserId(Long userId) {
        Employee employee = employeeMapper.selectOne(
                new LambdaQueryWrapper<Employee>().eq(Employee::getUserId, userId));
        if (employee == null) {
            return null;
        }
        return toVO(employee);
    }

    @Override
    public EmployeeVO getByIdAny(Long employeeId) {
        Employee employee = employeeMapper.selectById(employeeId);
        if (employee == null) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        return toVO(employee);
    }

    @Override
    public boolean existsByUserId(Long userId) {
        Long count = employeeMapper.selectCount(
                new LambdaQueryWrapper<Employee>().eq(Employee::getUserId, userId));
        return count != null && count > 0;
    }

    private Employee getEmployeeInStore(Long storeId, Long employeeId) {
        Employee employee = employeeMapper.selectById(employeeId);
        if (employee == null || !employee.getStoreId().equals(storeId)) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        return employee;
    }

    private EmployeeVO toVO(Employee employee) {
        EmployeeVO vo = new EmployeeVO();
        vo.setId(employee.getId());
        vo.setUserId(employee.getUserId());
        vo.setStoreId(employee.getStoreId());
        vo.setEmployeeNo(employee.getEmployeeNo());
        vo.setName(employee.getName());
        vo.setPhone(employee.getPhone());
        vo.setQualification(employee.getQualification());
        vo.setWorkStatus(employee.getWorkStatus());
        vo.setCreateTime(employee.getCreateTime());
        return vo;
    }
}
