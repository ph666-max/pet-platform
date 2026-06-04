package com.pet.module.schedule.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pet.common.exception.BizException;
import com.pet.common.exception.ErrorCode;
import com.pet.common.util.SnowflakeIdUtil;
import com.pet.module.schedule.dto.ScheduleGenerateDTO;
import com.pet.module.schedule.dto.ScheduleTemplateDTO;
import com.pet.module.schedule.entity.ScheduleInstance;
import com.pet.module.schedule.entity.ScheduleTemplate;
import com.pet.module.schedule.mapper.ScheduleInstanceMapper;
import com.pet.module.schedule.mapper.ScheduleTemplateMapper;
import com.pet.module.schedule.service.ScheduleService;
import com.pet.module.schedule.vo.TimeSlotVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.scripting.support.ResourceScriptSource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScheduleServiceImpl implements ScheduleService {

    private final ScheduleTemplateMapper templateMapper;
    private final ScheduleInstanceMapper instanceMapper;
    private final StringRedisTemplate redisTemplate;

    private DefaultRedisScript<Long> initScript;

    @PostConstruct
    public void init() {
        initScript = new DefaultRedisScript<>();
        initScript.setScriptSource(new ResourceScriptSource(new ClassPathResource("lua/slot_init.lua")));
        initScript.setResultType(Long.class);
    }

    @Override
    @Transactional
    public ScheduleTemplate createTemplate(ScheduleTemplateDTO dto) {
        ScheduleTemplate template = new ScheduleTemplate();
        template.setId(SnowflakeIdUtil.nextId());
        template.setStoreId(dto.getStoreId());
        template.setEmployeeId(dto.getEmployeeId());
        template.setServiceType(dto.getServiceType());
        template.setDayOfWeek(dto.getDayOfWeek());
        template.setTimeStart(dto.getTimeStart());
        template.setTimeEnd(dto.getTimeEnd());
        template.setMaxCapacity(dto.getMaxCapacity() != null ? dto.getMaxCapacity() : 10);
        templateMapper.insert(template);
        return template;
    }

    @Override
    @Transactional
    public ScheduleTemplate updateTemplate(Long id, ScheduleTemplateDTO dto) {
        ScheduleTemplate template = templateMapper.selectById(id);
        if (template == null) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        template.setStoreId(dto.getStoreId());
        template.setEmployeeId(dto.getEmployeeId());
        template.setServiceType(dto.getServiceType());
        template.setDayOfWeek(dto.getDayOfWeek());
        template.setTimeStart(dto.getTimeStart());
        template.setTimeEnd(dto.getTimeEnd());
        if (dto.getMaxCapacity() != null) {
            template.setMaxCapacity(dto.getMaxCapacity());
        }
        templateMapper.updateById(template);
        return template;
    }

    @Override
    @Transactional
    public void deleteTemplate(Long id) {
        templateMapper.deleteById(id);
    }

    @Override
    public ScheduleTemplate getTemplate(Long id) {
        ScheduleTemplate template = templateMapper.selectById(id);
        if (template == null) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        return template;
    }

    @Override
    public List<ScheduleTemplate> listTemplates(Long storeId, Integer serviceType) {
        LambdaQueryWrapper<ScheduleTemplate> wrapper = new LambdaQueryWrapper<ScheduleTemplate>()
                .eq(storeId != null, ScheduleTemplate::getStoreId, storeId)
                .eq(serviceType != null, ScheduleTemplate::getServiceType, serviceType)
                .orderByAsc(ScheduleTemplate::getDayOfWeek)
                .orderByAsc(ScheduleTemplate::getTimeStart);
        return templateMapper.selectList(wrapper);
    }

    @Override
    public List<ScheduleInstance> getInstances(Long storeId, LocalDate startDate, LocalDate endDate, Integer serviceType) {
        return instanceMapper.selectList(
                new LambdaQueryWrapper<ScheduleInstance>()
                        .eq(ScheduleInstance::getStoreId, storeId)
                        .eq(serviceType != null, ScheduleInstance::getServiceType, serviceType)
                        .ge(ScheduleInstance::getDate, startDate)
                        .le(ScheduleInstance::getDate, endDate)
                        .orderByAsc(ScheduleInstance::getDate)
                        .orderByAsc(ScheduleInstance::getTimeStart)
        );
    }

    @Override
    @Transactional
    public void updateInstanceCapacity(Long instanceId, Integer maxCapacity) {
        ScheduleInstance instance = instanceMapper.selectById(instanceId);
        if (instance == null) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        instance.setMaxCapacity(maxCapacity);
        instanceMapper.updateById(instance);
        String redisKey = String.format("booking:slot:%d:%s:%s",
                instance.getStoreId(), instance.getDate(), instance.getTimeStart());
        redisTemplate.execute(initScript, Collections.singletonList(redisKey),
                String.valueOf(maxCapacity));
    }

    @Override
    public void generateInstances(ScheduleGenerateDTO dto) {
        List<ScheduleTemplate> templates = templateMapper.selectList(
                new LambdaQueryWrapper<ScheduleTemplate>()
                        .eq(ScheduleTemplate::getStoreId, dto.getStoreId())
                        .eq(ScheduleTemplate::getServiceType, dto.getServiceType())
        );

        if (templates.isEmpty()) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "未找到排班模板");
        }

        LocalDate date = dto.getDateFrom();
        while (!date.isAfter(dto.getDateTo())) {
            DayOfWeek dow = date.getDayOfWeek();
            int dowValue = dow.getValue();

            for (ScheduleTemplate template : templates) {
                if (template.getDayOfWeek() != null && template.getDayOfWeek() != dowValue) {
                    continue;
                }

                ScheduleInstance instance = new ScheduleInstance();
                instance.setId(SnowflakeIdUtil.nextId());
                instance.setTemplateId(template.getId());
                instance.setStoreId(dto.getStoreId());
                instance.setServiceType(dto.getServiceType());
                instance.setDate(date);
                instance.setTimeStart(template.getTimeStart().toString());
                instance.setTimeEnd(template.getTimeEnd().toString());
                instance.setCurrentBookings(0);
                instance.setMaxCapacity(template.getMaxCapacity() != null ? template.getMaxCapacity() : 10);
                instanceMapper.insert(instance);

                String redisKey = String.format("booking:slot:%d:%s:%s",
                        dto.getStoreId(), date, template.getTimeStart());
                redisTemplate.execute(initScript, Collections.singletonList(redisKey),
                        String.valueOf(instance.getMaxCapacity()));
            }
            date = date.plusDays(1);
        }
    }

    @Override
    public List<TimeSlotVO> getAvailableSlots(Long storeId, LocalDate date, Integer serviceType) {
        List<ScheduleInstance> instances = instanceMapper.selectList(
                new LambdaQueryWrapper<ScheduleInstance>()
                        .eq(ScheduleInstance::getStoreId, storeId)
                        .eq(ScheduleInstance::getDate, date)
                        .eq(ScheduleInstance::getServiceType, serviceType)
                        .orderByAsc(ScheduleInstance::getTimeStart)
        );

        return instances.stream().map(inst -> {
            TimeSlotVO vo = new TimeSlotVO();
            vo.setTimeStart(inst.getTimeStart());
            vo.setTimeEnd(inst.getTimeEnd());
            vo.setMaxCapacity(inst.getMaxCapacity());
            vo.setCurrentBookings(inst.getCurrentBookings());
            vo.setAvailable(inst.getCurrentBookings() < inst.getMaxCapacity());
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public void lockTimeSlots(Long storeId, LocalDate date, Integer serviceType) {
        List<ScheduleInstance> instances = instanceMapper.selectList(
                new LambdaQueryWrapper<ScheduleInstance>()
                        .eq(ScheduleInstance::getStoreId, storeId)
                        .eq(ScheduleInstance::getDate, date)
                        .eq(ScheduleInstance::getServiceType, serviceType)
        );
        for (ScheduleInstance inst : instances) {
            inst.setMaxCapacity(0);
            instanceMapper.updateById(inst);
            String redisKey = String.format("booking:slot:%d:%s:%s", storeId, date, inst.getTimeStart());
            redisTemplate.delete(redisKey);
        }
    }

    @Override
    public void syncAllToRedis() {
        List<ScheduleInstance> instances = instanceMapper.selectList(null);
        for (ScheduleInstance inst : instances) {
            String redisKey = String.format("booking:slot:%d:%s:%s",
                    inst.getStoreId(), inst.getDate(), inst.getTimeStart());
            redisTemplate.execute(initScript, Collections.singletonList(redisKey),
                    String.valueOf(inst.getMaxCapacity()));
        }
        log.info("全量同步排班实例到 Redis: {} 条", instances.size());
    }

    @Override
    public void unlockTimeSlots(Long storeId, LocalDate date, Integer serviceType) {
        List<ScheduleTemplate> templates = templateMapper.selectList(
                new LambdaQueryWrapper<ScheduleTemplate>()
                        .eq(ScheduleTemplate::getStoreId, storeId)
                        .eq(ScheduleTemplate::getServiceType, serviceType)
        );
        if (templates.isEmpty()) return;

        List<ScheduleInstance> instances = instanceMapper.selectList(
                new LambdaQueryWrapper<ScheduleInstance>()
                        .eq(ScheduleInstance::getStoreId, storeId)
                        .eq(ScheduleInstance::getDate, date)
                        .eq(ScheduleInstance::getServiceType, serviceType)
        );
        for (ScheduleInstance inst : instances) {
            inst.setMaxCapacity(inst.getCurrentBookings() > 0 ? inst.getCurrentBookings() : 5);
            instanceMapper.updateById(inst);
        }
    }
}
