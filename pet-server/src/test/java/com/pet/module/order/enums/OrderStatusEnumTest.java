package com.pet.module.order.enums;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("订单状态机 - 状态流转校验")
class OrderStatusEnumTest {

    @Nested
    @DisplayName("零售订单")
    class RetailOrder {

        @ParameterizedTest
        @CsvSource({
            "10, 20",  // 待支付 → 待发货
            "10, 99",  // 待支付 → 已取消
            "20, 30",  // 待发货 → 运输中
            "20, 99",  // 待发货 → 已取消
            "30, 40",  // 运输中 → 待评价
            "40, 50"   // 待评价 → 已完成
        })
        @DisplayName("允许的流转")
        void allowedTransitions(int from, int to) {
            assertTrue(OrderStatusEnum.canTransition(OrderTypeEnum.RETAIL, from, to));
        }

        @ParameterizedTest
        @CsvSource({
            "10, 30",  // 待支付 → 运输中 (跳级)
            "10, 50",  // 待支付 → 已完成 (跳级)
            "30, 10",  // 运输中 → 待支付 (回退)
            "50, 10",  // 已完成 → 待支付 (终态)
            "99, 10",  // 已取消 → 待支付 (终态)
            "30, 99"   // 运输中 → 已取消 (不允许)
        })
        @DisplayName("禁止的流转")
        void forbiddenTransitions(int from, int to) {
            assertFalse(OrderStatusEnum.canTransition(OrderTypeEnum.RETAIL, from, to));
        }
    }

    @Nested
    @DisplayName("服务订单")
    class ServiceOrder {

        @ParameterizedTest
        @CsvSource({
            "10, 20",  // 待支付 → 待到店
            "10, 99",  // 待支付 → 已取消
            "20, 30",  // 待到店 → 服务中
            "20, 99",  // 待到店 → 已取消
            "30, 40",  // 服务中 → 待评价
            "40, 50"   // 待评价 → 已完成
        })
        @DisplayName("允许的流转")
        void allowedTransitions(int from, int to) {
            assertTrue(OrderStatusEnum.canTransition(OrderTypeEnum.SERVICE, from, to));
        }

        @Test
        @DisplayName("服务中不可取消（与零售运输中相同限制）")
        void inServiceCannotCancel() {
            assertFalse(OrderStatusEnum.canTransition(OrderTypeEnum.SERVICE, 30, 99));
        }
    }

    @Nested
    @DisplayName("寄养订单")
    class FosterOrder {

        @ParameterizedTest
        @CsvSource({
            "10, 50",  // 待支付 → 已完成
            "10, 99"   // 待支付 → 已取消
        })
        @DisplayName("允许的流转")
        void allowedTransitions(int from, int to) {
            assertTrue(OrderStatusEnum.canTransition(OrderTypeEnum.FOSTER, from, to));
        }

        @Test
        @DisplayName("寄养无中间状态，不能走到待发货/运输中")
        void noIntermediateStates() {
            assertFalse(OrderStatusEnum.canTransition(OrderTypeEnum.FOSTER, 10, 20));
            assertFalse(OrderStatusEnum.canTransition(OrderTypeEnum.FOSTER, 10, 30));
            assertFalse(OrderStatusEnum.canTransition(OrderTypeEnum.FOSTER, 10, 40));
        }
    }

    @Test
    @DisplayName("未知状态码抛异常")
    void unknownStatusCode() {
        assertThrows(IllegalArgumentException.class, () -> OrderStatusEnum.fromCode(88));
    }

    @Test
    @DisplayName("未知订单类型抛异常")
    void unknownOrderType() {
        assertThrows(IllegalArgumentException.class, () -> OrderTypeEnum.fromCode(99));
    }

    @Test
    @DisplayName("三种订单类型覆盖完整性")
    void orderTypeCoverage() {
        assertEquals(3, OrderTypeEnum.values().length);
        assertEquals(OrderTypeEnum.RETAIL, OrderTypeEnum.fromCode(1));
        assertEquals(OrderTypeEnum.SERVICE, OrderTypeEnum.fromCode(2));
        assertEquals(OrderTypeEnum.FOSTER, OrderTypeEnum.fromCode(3));
    }
}
