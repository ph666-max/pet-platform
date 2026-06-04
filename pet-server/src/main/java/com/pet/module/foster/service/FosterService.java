package com.pet.module.foster.service;

import com.pet.common.vo.PageVO;
import com.pet.module.foster.dto.FosterCheckinDTO;
import com.pet.module.foster.dto.FosterQueryDTO;
import com.pet.module.foster.vo.FosterAdminVO;
import com.pet.module.foster.vo.FosterDetailVO;
import com.pet.module.foster.vo.FosterRecordVO;
import com.pet.module.foster.vo.FosterReportVO;
import com.pet.module.foster.vo.FosterSettlementVO;

import java.util.List;

public interface FosterService {

    FosterRecordVO checkin(Long userId, FosterCheckinDTO dto);

    FosterRecordVO getById(Long userId, Long recordId);

    FosterSettlementVO settleFoster(Long userId, Long recordId);

    void cancel(Long userId, Long recordId);

    void checkIn(Long userId, Long recordId);

    List<FosterRecordVO> getMyRecords(Long userId);

    FosterDetailVO getDetailWithLogs(Long userId, Long recordId);

    PageVO<FosterAdminVO> adminQuery(FosterQueryDTO dto);

    FosterReportVO getFosterReport();

    /** 结算费用预览（只读，不修改数据库） */
    FosterSettlementVO previewSettlement(Long recordId);

    /** 确认结算：创建寄养订单 + 更新状态为待结算 + 通知用户 */
    FosterSettlementVO confirmSettlement(Long recordId);
}
