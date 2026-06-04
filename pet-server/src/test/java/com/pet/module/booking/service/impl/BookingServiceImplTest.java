package com.pet.module.booking.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pet.common.exception.BizException;
import com.pet.module.booking.dto.BookingCreateDTO;
import com.pet.module.booking.entity.ServiceBooking;
import com.pet.module.booking.mapper.ServiceBookingMapper;
import com.pet.module.pet.service.PetService;
import com.pet.module.store.service.StoreService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("预约服务 - Redis Lua 防超卖 + DB 兜底")
class BookingServiceImplTest {

    @InjectMocks
    private BookingServiceImpl bookingService;

    @Mock
    private ServiceBookingMapper bookingMapper;

    @Mock
    private StoreService storeService;

    @Mock
    private PetService petService;

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ObjectMapper objectMapper;

    private BookingCreateDTO dto;

    @BeforeEach
    void setUp() {
        // 手动初始化 Lua 脚本（@PostConstruct 不会被 Mockito 调用）
        DefaultRedisScript<Long> deductScript = new DefaultRedisScript<>();
        deductScript.setScriptText("return 1");
        deductScript.setResultType(Long.class);
        ReflectionTestUtils.setField(bookingService, "deductScript", deductScript);

        DefaultRedisScript<Long> rollbackScript = new DefaultRedisScript<>();
        rollbackScript.setScriptText("return 1");
        rollbackScript.setResultType(Long.class);
        ReflectionTestUtils.setField(bookingService, "rollbackScript", rollbackScript);

        dto = new BookingCreateDTO();
        dto.setStoreId(1L);
        dto.setPetId(100L);
        dto.setServiceType("美容");
        dto.setBookingDate(LocalDate.of(2026, 6, 10));
        dto.setTimeStart("09:00");
        dto.setTimeEnd("11:00");
    }

    @Test
    @DisplayName("正常预约：Redis 扣减成功 + DB 插入成功")
    void createBooking_success() {
        // Redis 扣减返回 1（成功）
        when(redisTemplate.execute(any(), anyList(), anyString())).thenReturn(1L);
        // DB 插入成功
        when(bookingMapper.insert(any(ServiceBooking.class))).thenReturn(1);
        when(storeService.getNameById(1L)).thenReturn("宠物之家");
        when(petService.getNameById(100L)).thenReturn("豆豆");

        var result = bookingService.createBooking(123L, dto);

        assertNotNull(result);
        assertEquals(1L, result.getStoreId());
        assertEquals(100L, result.getPetId());

        // 验证 DB 插入了正确的记录
        ArgumentCaptor<ServiceBooking> captor = ArgumentCaptor.forClass(ServiceBooking.class);
        verify(bookingMapper).insert(captor.capture());
        ServiceBooking saved = captor.getValue();
        assertEquals(123L, saved.getUserId());
        assertEquals(1L, saved.getStoreId());
        assertEquals("09:00", saved.getTimeStart());
    }

    @Test
    @DisplayName("时段已满：Redis 返回负数，直接拒绝，不操作 DB")
    void createBooking_slotFull() {
        // Redis 返回 -1 表示已满
        when(redisTemplate.execute(any(), anyList(), anyString())).thenReturn(-1L);

        BizException ex = assertThrows(BizException.class,
                () -> bookingService.createBooking(123L, dto));

        assertTrue(ex.getMessage().contains("约满"));
        // DB 不应该有任何写操作
        verify(bookingMapper, never()).insert(any());
    }

    @Test
    @DisplayName("DB 唯一索引冲突：Redis 扣减成功但 DB 插入失败，回滚 Redis 库存")
    void createBooking_duplicateKey_rollbackRedis() {
        // Redis 扣减成功
        when(redisTemplate.execute(any(DefaultRedisScript.class), anyList(), anyString()))
                .thenReturn(1L);

        // DB 插入抛 DuplicateKeyException（唯一索引冲突）
        when(bookingMapper.insert(any(ServiceBooking.class)))
                .thenThrow(new DuplicateKeyException("Duplicate entry"));

        BizException ex = assertThrows(BizException.class,
                () -> bookingService.createBooking(123L, dto));

        assertTrue(ex.getMessage().contains("已被抢占"));
        // 验证调用了 Redis 回滚脚本（第 2 次 execute 是 rollback）
        verify(redisTemplate, times(2)).execute(any(), anyList(), anyString());
    }

    @Test
    @DisplayName("Redis 不可用时降级：跳过 Redis，仅依赖 DB 唯一索引")
    void createBooking_redisUnavailable_fallbackToDb() {
        // Redis 抛异常（不可用）
        when(redisTemplate.execute(any(), anyList(), anyString()))
                .thenThrow(new RuntimeException("Redis connection refused"));
        // DB 插入成功
        when(bookingMapper.insert(any(ServiceBooking.class))).thenReturn(1);
        when(storeService.getNameById(1L)).thenReturn("宠物之家");
        when(petService.getNameById(100L)).thenReturn("豆豆");

        // 应该成功（降级到纯 DB）
        var result = bookingService.createBooking(123L, dto);
        assertNotNull(result);

        // 不应该调用回滚脚本（因为 Redis 本身就不可用）
        // execute 被调了 1 次（deduct 失败），不应该有第 2 次
        verify(redisTemplate, times(1)).execute(any(), anyList(), anyString());
    }
}
