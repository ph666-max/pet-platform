package com.pet.module.foster.service;

import com.pet.module.foster.dto.FosterLogDTO;
import com.pet.module.foster.vo.FosterLogVO;

import java.util.List;

public interface FosterLogService {

    FosterLogVO createLog(Long userId, Long recordId, FosterLogDTO dto);

    List<FosterLogVO> getLogs(Long userId, Long recordId);

    /** 管理员/员工接口：不校验用户归属 */
    List<FosterLogVO> getLogsByRecordId(Long recordId);

    /** 管理员/员工接口：不校验用户归属 */
    FosterLogVO createLogAsStaff(Long recordId, FosterLogDTO dto, Long employeeId);
}
