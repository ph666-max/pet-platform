package com.pet.module.dashboard.service;

import com.pet.common.dto.PageDTO;
import com.pet.common.vo.PageVO;
import com.pet.module.dashboard.vo.DashboardVO;

public interface DashboardService {

    DashboardVO getStats();

    Object getRoles();

    PageVO<Object> getOperationLogs(PageDTO pageDTO);
}
