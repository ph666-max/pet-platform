package com.pet.common.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pet.common.entity.OperationLogEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OperationLogMapper extends BaseMapper<OperationLogEntity> {
}
