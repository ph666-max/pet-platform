package com.pet.module.schedule.service;

import com.pet.module.schedule.dto.ScheduleGenerateDTO;
import com.pet.module.schedule.dto.ScheduleTemplateDTO;
import com.pet.module.schedule.entity.ScheduleInstance;
import com.pet.module.schedule.entity.ScheduleTemplate;
import com.pet.module.schedule.vo.TimeSlotVO;

import java.time.LocalDate;
import java.util.List;

public interface ScheduleService {

    // ========== 排班模板 CRUD（管理后台） ==========

    ScheduleTemplate createTemplate(ScheduleTemplateDTO dto);

    ScheduleTemplate updateTemplate(Long id, ScheduleTemplateDTO dto);

    void deleteTemplate(Long id);

    ScheduleTemplate getTemplate(Long id);

    List<ScheduleTemplate> listTemplates(Long storeId, Integer serviceType);

    // ========== 排班实例管理 ==========

    /** 根据模板生成排班实例 + Redis 时段库存初始化 */
    void generateInstances(ScheduleGenerateDTO dto);

    /** 查询指定门店+日期范围的排班实例 */
    List<ScheduleInstance> getInstances(Long storeId, LocalDate startDate, LocalDate endDate, Integer serviceType);

    /** 手动更新某个实例的最大容量 */
    void updateInstanceCapacity(Long instanceId, Integer maxCapacity);

    /** 查询指定门店+日期的可用时段（用户端） */
    List<TimeSlotVO> getAvailableSlots(Long storeId, LocalDate date, Integer serviceType);

    // ========== 员工操作 ==========

    /** 员工请假锁时段（将 max_capacity 设为 0） */
    void lockTimeSlots(Long storeId, LocalDate date, Integer serviceType);

    /** 解锁时段（恢复原 max_capacity） */
    void unlockTimeSlots(Long storeId, LocalDate date, Integer serviceType);

    /** 全量同步排班实例到 Redis（Redis 数据丢失时兜底恢复） */
    void syncAllToRedis();
}
