package com.pet.module.foster.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
// FIXED by Claude: 使用 FosterStatusEnum 替代硬编码
import com.pet.common.exception.BizException;
import com.pet.module.foster.dto.FosterLogDTO;
import com.pet.module.foster.entity.FosterLog;
import com.pet.module.foster.entity.FosterRecord;
import com.pet.module.foster.enums.FosterStatusEnum;
import com.pet.module.foster.mapper.FosterLogMapper;
import com.pet.module.foster.mapper.FosterRecordMapper;
import com.pet.module.foster.service.FosterLogService;
import com.pet.module.foster.vo.FosterLogVO;
import com.pet.module.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class FosterLogServiceImpl implements FosterLogService {

    private final FosterLogMapper fosterLogMapper;
    private final FosterRecordMapper fosterRecordMapper;
    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public FosterLogVO createLog(Long userId, Long recordId, FosterLogDTO dto) {
        // 校验寄养记录存在且属于当前用户
        FosterRecord record = fosterRecordMapper.selectById(recordId);
        if (record == null || !record.getUserId().equals(userId)) {
            throw new BizException("寄养记录不存在");
        }
        if (record.getStatus() != FosterStatusEnum.FOSTERING.getCode()) {
            throw new BizException("当前寄养状态不允许录入日志");
        }

        FosterLog fosterLog = new FosterLog();
        fosterLog.setRecordId(recordId);
        fosterLog.setFoodAmount(dto.getFoodAmount());
        fosterLog.setStoolStatus(dto.getStoolStatus());
        fosterLog.setSpiritStatus(dto.getSpiritStatus());
        fosterLog.setNote(dto.getNote());
        fosterLog.setLogDate(LocalDate.now());
        fosterLog.setVideoUrl(dto.getVideoUrl());
        // photoUrls: List<String> → JSON string
        if (dto.getPhotoUrls() != null && !dto.getPhotoUrls().isEmpty()) {
            try {
                fosterLog.setPhotoUrls(objectMapper.writeValueAsString(dto.getPhotoUrls()));
            } catch (JsonProcessingException e) {
                throw new BizException("照片数据格式错误");
            }
        }

        fosterLogMapper.insert(fosterLog);

        // 异步通知：推送失败不影响日志创建主流程 [ARCH-002]
        try {
            notificationService.sendFosterLogUpdate(record.getUserId(), recordId);
        } catch (Exception e) {
            log.error("寄养日志通知推送失败: recordId={}", recordId, e);
        }

        return convertToVO(fosterLog, null);
    }

    @Override
    public List<FosterLogVO> getLogs(Long userId, Long recordId) {
        // 校验寄养记录存在且属于当前用户
        FosterRecord record = fosterRecordMapper.selectById(recordId);
        if (record == null || !record.getUserId().equals(userId)) {
            throw new BizException("寄养记录不存在");
        }

        List<FosterLog> logs = fosterLogMapper.selectList(
                new LambdaQueryWrapper<FosterLog>()
                        .eq(FosterLog::getRecordId, recordId)
                        .orderByDesc(FosterLog::getLogDate)
        );
        return logs.stream()
                .map(log -> convertToVO(log, null))
                .collect(Collectors.toList());
    }

    @Override
    public List<FosterLogVO> getLogsByRecordId(Long recordId) {
        List<FosterLog> logs = fosterLogMapper.selectList(
                new LambdaQueryWrapper<FosterLog>()
                        .eq(FosterLog::getRecordId, recordId)
                        .orderByDesc(FosterLog::getLogDate)
        );
        return logs.stream()
                .map(log -> convertToVO(log, null))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public FosterLogVO createLogAsStaff(Long recordId, FosterLogDTO dto, Long employeeId) {
        FosterRecord record = fosterRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BizException("寄养记录不存在");
        }
        if (record.getStatus() != FosterStatusEnum.FOSTERING.getCode()) {
            throw new BizException("当前寄养状态不允许录入日志");
        }

        FosterLog fosterLog = new FosterLog();
        fosterLog.setRecordId(recordId);
        fosterLog.setEmployeeId(employeeId);
        fosterLog.setFoodAmount(dto.getFoodAmount());
        fosterLog.setStoolStatus(dto.getStoolStatus());
        fosterLog.setSpiritStatus(dto.getSpiritStatus());
        fosterLog.setNote(dto.getNote());
        fosterLog.setLogDate(LocalDate.now());
        fosterLog.setVideoUrl(dto.getVideoUrl());
        if (dto.getPhotoUrls() != null && !dto.getPhotoUrls().isEmpty()) {
            try {
                fosterLog.setPhotoUrls(objectMapper.writeValueAsString(dto.getPhotoUrls()));
            } catch (JsonProcessingException e) {
                throw new BizException("照片数据格式错误");
            }
        }

        fosterLogMapper.insert(fosterLog);

        try {
            notificationService.sendFosterLogUpdate(record.getUserId(), recordId);
        } catch (Exception e) {
            log.error("寄养日志通知推送失败: recordId={}", recordId, e);
        }

        return convertToVO(fosterLog, null);
    }

    private FosterLogVO convertToVO(FosterLog log, String petName) {
        FosterLogVO vo = new FosterLogVO();
        vo.setId(log.getId());
        vo.setRecordId(log.getRecordId());
        vo.setFoodAmount(log.getFoodAmount());
        vo.setStoolStatus(log.getStoolStatus());
        vo.setSpiritStatus(log.getSpiritStatus());
        vo.setNote(log.getNote());
        vo.setVideoUrl(log.getVideoUrl());
        vo.setLogDate(log.getLogDate());
        vo.setPetName(petName);
        vo.setCreateTime(log.getCreateTime());
        // photoUrls: JSON string → List<String>
        if (log.getPhotoUrls() != null) {
            try {
                vo.setPhotoUrls(objectMapper.readValue(log.getPhotoUrls(), new TypeReference<List<String>>() {}));
            } catch (JsonProcessingException e) {
                vo.setPhotoUrls(Collections.emptyList());
            }
        }
        return vo;
    }
}
