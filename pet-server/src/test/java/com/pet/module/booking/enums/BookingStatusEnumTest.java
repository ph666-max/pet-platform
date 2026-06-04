package com.pet.module.booking.enums;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("预约状态机 - 状态流转校验")
class BookingStatusEnumTest {

    @ParameterizedTest
    @CsvSource({
        "0, 1",  // 待确认 → 已确认
        "0, 4",  // 待确认 → 已取消
        "1, 2",  // 已确认 → 服务中
        "1, 4",  // 已确认 → 已取消
        "2, 3"   // 服务中 → 已完成
    })
    @DisplayName("允许的流转")
    void allowedTransitions(int from, int to) {
        assertTrue(BookingStatusEnum.canTransition(from, to));
    }

    @ParameterizedTest
    @CsvSource({
        "0, 2",  // 待确认 → 服务中 (跳过已确认)
        "0, 3",  // 待确认 → 已完成 (跳级)
        "1, 0",  // 已确认 → 待确认 (回退)
        "2, 0",  // 服务中 → 待确认 (回退)
        "3, 0",  // 已完成 → 待确认 (终态)
        "4, 0",  // 已取消 → 待确认 (终态)
        "3, 4",  // 已完成 → 已取消 (终态)
        "4, 3"   // 已取消 → 已完成 (终态)
    })
    @DisplayName("禁止的流转")
    void forbiddenTransitions(int from, int to) {
        assertFalse(BookingStatusEnum.canTransition(from, to));
    }

    @Test
    @DisplayName("已完成和已取消是终态，不可流转到任何状态")
    void terminalStates() {
        for (int target = 0; target <= 4; target++) {
            assertFalse(BookingStatusEnum.canTransition(3, target),
                "已完成(3)不应能流转到" + target);
            assertFalse(BookingStatusEnum.canTransition(4, target),
                "已取消(4)不应能流转到" + target);
        }
    }

    @Test
    @DisplayName("枚举值完整性")
    void enumCompleteness() {
        assertEquals(5, BookingStatusEnum.values().length);
        assertEquals(0, BookingStatusEnum.PENDING_CONFIRM.getCode());
        assertEquals(3, BookingStatusEnum.COMPLETED.getCode());
        assertEquals(4, BookingStatusEnum.CANCELLED.getCode());
    }
}
