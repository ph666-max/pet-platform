#!/bin/bash
# Phase 6 验证脚本：编译 + 架构铁律 + 模块完整性 + 运营大屏/报表/RBAC/数据权限
set -e

echo "=========================================="
echo " Phase 6 验证脚本"
echo "=========================================="

# 1. 编译检查
echo ""
echo "[1/21] 编译检查..."
cd "$(dirname "$0")/.."
mvn compile -q 2>&1
if [ $? -eq 0 ]; then
    echo "  ✅ 编译通过"
else
    echo "  ❌ 编译失败"
    exit 1
fi

# 2. [API-001] 接口前缀检查
echo ""
echo "[2/21] [API-001] 接口前缀 /api/v1/ 检查..."
CONTROLLERS=$(find src/main/java -name "*Controller.java" -path "*/module/*")
PREFIX_OK=true
for f in $CONTROLLERS; do
    if grep -q '@RequestMapping' "$f"; then
        if ! grep -q '"/v1' "$f"; then
            echo "  ❌ $f 缺少 /v1/ 前缀"
            PREFIX_OK=false
        fi
    fi
done
if $PREFIX_OK; then
    echo "  ✅ 所有 Controller 使用 /v1/ 前缀"
fi

# 3. [ARCH-004] Controller 边界检查
echo ""
echo "[3/21] [ARCH-004] Controller 边界检查..."
CTRL_OK=true
for f in $CONTROLLERS; do
    if grep -q 'try\s*{' "$f"; then
        echo "  ❌ $f 包含 try-catch（禁止吞异常）"
        CTRL_OK=false
    fi
    if grep -q 'BigDecimal.*multiply\|BigDecimal.*divide' "$f"; then
        echo "  ❌ $f 包含金额计算（应在 Service 层）"
        CTRL_OK=false
    fi
done
if $CTRL_OK; then
    echo "  ✅ Controller 边界合规"
fi

# 4. [ARCH-001] 模块通信检查
echo ""
echo "[4/21] [ARCH-001] 模块通信检查..."
MODULE_OK=true
SERVICES=$(find src/main/java -name "*ServiceImpl.java" -path "*/module/*")
for f in $SERVICES; do
    MODULE=$(echo "$f" | sed -n 's|.*/module/\([^/]*\)/.*|\1|p')
    OTHER_MAPPER=$(grep -oE 'private final [A-Za-z]+ [A-Za-z]+Mapper' "$f" | awk '{print $NF}' | while read mapper; do
        MAPPER_FILE=$(find src/main/java -name "${mapper}.java" -path "*/mapper/*" | head -1)
        if [ -n "$MAPPER_FILE" ]; then
            MAPPER_MODULE=$(echo "$MAPPER_FILE" | sed -n 's|.*/module/\([^/]*\)/.*|\1|p')
            if [ "$MAPPER_MODULE" != "$MODULE" ] && [ -n "$MAPPER_MODULE" ]; then
                echo "$mapper(来自 $MAPPER_MODULE 模块)"
            fi
        fi
    done)
    if [ -n "$OTHER_MAPPER" ]; then
        echo "  ❌ $f 注入了其他模块的 Mapper: $OTHER_MAPPER"
        MODULE_OK=false
    fi
done
if $MODULE_OK; then
    echo "  ✅ 模块通信合规"
fi

# 5. [SEC-001] 安全检查
echo ""
echo "[5/21] [SEC-001] 安全检查..."
SEC_OK=true
JAVA_FILES=$(find src/main/java -name "*.java")
for f in $JAVA_FILES; do
    if grep -qiE 'log\.[a-z]+.*password|log\.[a-z]+.*token|log\.[a-z]+.*密码' "$f" 2>/dev/null; then
        echo "  ⚠️  $f 日志可能包含敏感信息"
        SEC_OK=false
    fi
done
if grep -r 'BCrypt\|passwordEncoder.encode' src/main/java --include="*ServiceImpl.java" -q; then
    echo "  ✅ 密码使用 BCrypt 加密"
else
    echo "  ⚠️  未发现 BCrypt 密码加密"
    SEC_OK=false
fi
if $SEC_OK; then
    echo "  ✅ 安全检查通过"
fi

# 6. [DB-001] 金额字段检查
echo ""
echo "[6/21] [DB-001] 金额字段检查..."
MONEY_OK=true
ENTITIES=$(find src/main/java -name "*.java" -path "*/entity/*")
for f in $ENTITIES; do
    if grep -qE 'private (Float|Double) .*amount|private (Float|Double) .*price|private (Float|Double) .*fee' "$f" 2>/dev/null; then
        echo "  ❌ $f 金额字段使用了 Float/Double（必须 BigDecimal）"
        MONEY_OK=false
    fi
done
if $MONEY_OK; then
    echo "  ✅ 金额字段合规"
fi

# 7. 模块完整性检查（Phase 2）
echo ""
echo "[7/21] 模块完整性检查（Phase 2）..."
MODULE_OK=true

# 订单模块
if [ -f "src/main/java/com/pet/module/order/entity/Order.java" ] && \
   [ -f "src/main/java/com/pet/module/order/service/OrderService.java" ] && \
   [ -f "src/main/java/com/pet/module/order/controller/OrderController.java" ]; then
    echo "  ✅ 订单模块完整"
else
    echo "  ❌ 订单模块不完整"
    MODULE_OK=false
fi

# 支付模块
if [ -f "src/main/java/com/pet/module/payment/entity/PayOrder.java" ] && \
   [ -f "src/main/java/com/pet/module/payment/service/PayService.java" ] && \
   [ -f "src/main/java/com/pet/module/payment/controller/PayController.java" ]; then
    echo "  ✅ 支付模块完整"
else
    echo "  ❌ 支付模块不完整"
    MODULE_OK=false
fi

# 购物车模块
if [ -f "src/main/java/com/pet/module/order/entity/CartItem.java" ] && \
   [ -f "src/main/java/com/pet/module/order/service/CartService.java" ] && \
   [ -f "src/main/java/com/pet/module/order/controller/CartController.java" ]; then
    echo "  ✅ 购物车模块完整"
else
    echo "  ❌ 购物车模块不完整"
    MODULE_OK=false
fi

# 退款模块
if [ -f "src/main/java/com/pet/module/payment/entity/RefundOrder.java" ] && \
   [ -f "src/main/java/com/pet/module/payment/service/RefundService.java" ] && \
   [ -f "src/main/java/com/pet/module/payment/controller/RefundController.java" ]; then
    echo "  ✅ 退款模块完整"
else
    echo "  ❌ 退款模块不完整"
    MODULE_OK=false
fi

# 配送模块
if [ -f "src/main/java/com/pet/module/logistics/entity/DeliveryTemplate.java" ] && \
   [ -f "src/main/java/com/pet/module/logistics/service/DeliveryService.java" ] && \
   [ -f "src/main/java/com/pet/module/logistics/controller/DeliveryController.java" ]; then
    echo "  ✅ 配送模块完整"
else
    echo "  ❌ 配送模块不完整"
    MODULE_OK=false
fi

if $MODULE_OK; then
    echo "  ✅ Phase 2 模块完整"
fi

# 8. [STORE-001] 门店/员工模块完整性检查
echo ""
echo "[8/21] [STORE-001] 门店/员工模块完整性检查..."
STORE_OK=true
if [ -f "src/main/java/com/pet/module/store/entity/Store.java" ] && \
   [ -f "src/main/java/com/pet/module/store/entity/Employee.java" ] && \
   [ -f "src/main/java/com/pet/module/store/service/StoreService.java" ] && \
   [ -f "src/main/java/com/pet/module/store/service/EmployeeService.java" ] && \
   [ -f "src/main/java/com/pet/module/store/controller/StoreController.java" ] && \
   [ -f "src/main/java/com/pet/module/store/controller/EmployeeController.java" ]; then
    echo "  ✅ 门店/员工模块完整"
else
    echo "  ❌ 门店/员工模块不完整"
    STORE_OK=false
fi
if $STORE_OK; then
    echo "  ✅ 门店/员工模块检查通过"
fi

# 9. [SCHEDULE-001] 排班模块完整性检查
echo ""
echo "[9/21] [SCHEDULE-001] 排班模块完整性检查..."
SCHED_OK=true
if [ -f "src/main/java/com/pet/module/schedule/entity/ScheduleTemplate.java" ] && \
   [ -f "src/main/java/com/pet/module/schedule/entity/ScheduleInstance.java" ] && \
   [ -f "src/main/java/com/pet/module/schedule/service/ScheduleService.java" ] && \
   [ -f "src/main/java/com/pet/module/schedule/service/impl/ScheduleServiceImpl.java" ]; then
    echo "  ✅ 排班模块完整"
else
    echo "  ❌ 排班模块不完整"
    SCHED_OK=false
fi
if $SCHED_OK; then
    echo "  ✅ 排班模块检查通过"
fi

# 10. [BOOKING-001] 预约模块完整性检查
echo ""
echo "[10/21] [BOOKING-001] 预约模块完整性检查..."
BOOK_OK=true
if [ -f "src/main/java/com/pet/module/booking/entity/ServiceBooking.java" ] && \
   [ -f "src/main/java/com/pet/module/booking/service/BookingService.java" ] && \
   [ -f "src/main/java/com/pet/module/booking/service/BookingCheckinService.java" ] && \
   [ -f "src/main/java/com/pet/module/booking/controller/BookingController.java" ] && \
   [ -f "src/main/java/com/pet/module/booking/controller/BookingCheckinController.java" ]; then
    echo "  ✅ 预约模块完整"
else
    echo "  ❌ 预约模块不完整"
    BOOK_OK=false
fi
if $BOOK_OK; then
    echo "  ✅ 预约模块检查通过"
fi

# 11. [NOTIFY-001] 通知模块完整性检查
echo ""
echo "[11/21] [NOTIFY-001] 通知模块完整性检查..."
NOTIFY_OK=true
if [ -f "src/main/java/com/pet/module/notification/entity/Notification.java" ] && \
   [ -f "src/main/java/com/pet/module/notification/service/NotificationService.java" ] && \
   [ -f "src/main/java/com/pet/module/notification/service/impl/NotificationServiceImpl.java" ]; then
    echo "  ✅ 通知模块完整"
else
    echo "  ❌ 通知模块不完整"
    NOTIFY_OK=false
fi
if $NOTIFY_OK; then
    echo "  ✅ 通知模块检查通过"
fi

# 12. [FOSTER-001] 寄养模块完整性检查
echo ""
echo "[12/21] [FOSTER-001] 寄养模块完整性检查..."
FOSTER_OK=true
if [ -f "src/main/java/com/pet/module/foster/entity/FosterRecord.java" ] && \
   [ -f "src/main/java/com/pet/module/foster/entity/FosterLog.java" ] && \
   [ -f "src/main/java/com/pet/module/foster/service/FosterService.java" ] && \
   [ -f "src/main/java/com/pet/module/foster/service/FosterLogService.java" ] && \
   [ -f "src/main/java/com/pet/module/foster/controller/FosterController.java" ] && \
   [ -f "src/main/java/com/pet/module/foster/controller/FosterAdminController.java" ]; then
    echo "  ✅ 寄养模块完整"
else
    echo "  ❌ 寄养模块不完整"
    FOSTER_OK=false
fi
if $FOSTER_OK; then
    echo "  ✅ 寄养模块检查通过"
fi

# 13. [FOSTER-002] 寄养费用字段检查
echo ""
echo "[13/21] [FOSTER-002] 寄养费用字段检查..."
FEE_OK=true
FOSTER_ENTITIES=$(find src/main/java -name "*.java" -path "*/foster/entity/*")
for f in $FOSTER_ENTITIES; do
    if grep -qE 'private (Float|Double) .*fee' "$f" 2>/dev/null; then
        echo "  ❌ $f 费用字段使用了 Float/Double（必须 BigDecimal）"
        FEE_OK=false
    fi
done
if grep -q 'BigDecimal' src/main/java/com/pet/module/foster/entity/FosterRecord.java 2>/dev/null; then
    echo "  ✅ FosterRecord 费用字段使用 BigDecimal"
else
    echo "  ❌ FosterRecord 费用字段未使用 BigDecimal"
    FEE_OK=false
fi
if $FEE_OK; then
    echo "  ✅ 寄养费用字段检查通过"
fi

# 14. [REVIEW-001] 评价模块完整性检查
echo ""
echo "[14/21] [REVIEW-001] 评价模块完整性检查..."
REVIEW_OK=true
if [ -f "src/main/java/com/pet/module/review/entity/Review.java" ] && \
   [ -f "src/main/java/com/pet/module/review/mapper/ReviewMapper.java" ] && \
   [ -f "src/main/java/com/pet/module/review/service/ReviewService.java" ] && \
   [ -f "src/main/java/com/pet/module/review/service/impl/ReviewServiceImpl.java" ] && \
   [ -f "src/main/java/com/pet/module/review/controller/ReviewController.java" ]; then
    echo "  ✅ 评价模块完整"
else
    echo "  ❌ 评价模块不完整"
    REVIEW_OK=false
fi
# [DB-001] star字段必须TINYINT
if grep -q 'private Integer star' src/main/java/com/pet/module/review/entity/Review.java 2>/dev/null; then
    echo "  ✅ Review.star 类型正确"
else
    echo "  ❌ Review.star 必须为 Integer(TINYINT)"
    REVIEW_OK=false
fi
if $REVIEW_OK; then
    echo "  ✅ 评价模块检查通过"
fi

# 15. [COUPON-001] 优惠券模块完整性检查
echo ""
echo "[15/21] [COUPON-001] 优惠券模块完整性检查..."
COUPON_OK=true
if [ -f "src/main/java/com/pet/module/marketing/entity/Coupon.java" ] && \
   [ -f "src/main/java/com/pet/module/marketing/entity/UserCoupon.java" ] && \
   [ -f "src/main/java/com/pet/module/marketing/mapper/CouponMapper.java" ] && \
   [ -f "src/main/java/com/pet/module/marketing/mapper/UserCouponMapper.java" ] && \
   [ -f "src/main/java/com/pet/module/marketing/service/CouponService.java" ] && \
   [ -f "src/main/java/com/pet/module/marketing/service/impl/CouponServiceImpl.java" ] && \
   [ -f "src/main/java/com/pet/module/marketing/controller/CouponController.java" ]; then
    echo "  ✅ 优惠券模块完整"
else
    echo "  ❌ 优惠券模块不完整"
    COUPON_OK=false
fi
# [DB-001] 金额字段检查
if grep -qE 'private (Float|Double) .*amount|private (Float|Double) .*threshold' src/main/java/com/pet/module/marketing/entity/Coupon.java 2>/dev/null; then
    echo "  ❌ Coupon 金额字段使用了 Float/Double（必须 BigDecimal）"
    COUPON_OK=false
else
    echo "  ✅ 优惠券金额字段合规"
fi
if $COUPON_OK; then
    echo "  ✅ 优惠券模块检查通过"
fi

# 16. [REFUND-001] 退款模块完整性检查
echo ""
echo "[16/21] [REFUND-001] 退款模块完整性检查..."
REFUND_OK=true
if [ -f "src/main/java/com/pet/module/payment/entity/RefundOrder.java" ] && \
   [ -f "src/main/java/com/pet/module/payment/mapper/RefundOrderMapper.java" ] && \
   [ -f "src/main/java/com/pet/module/payment/service/RefundService.java" ] && \
   [ -f "src/main/java/com/pet/module/payment/service/impl/RefundServiceImpl.java" ] && \
   [ -f "src/main/java/com/pet/module/payment/controller/RefundController.java" ] && \
   [ -f "src/main/java/com/pet/module/payment/controller/RefundAdminController.java" ] && \
   [ -f "src/main/java/com/pet/event/RefundApprovedEvent.java" ] && \
   [ -f "src/main/java/com/pet/event/RefundEventSubscriber.java" ]; then
    echo "  ✅ 退款模块完整"
else
    echo "  ❌ 退款模块不完整"
    REFUND_OK=false
fi
# [ARCH-002] 事件订阅检查
if grep -q '@TransactionalEventListener' src/main/java/com/pet/event/RefundEventSubscriber.java 2>/dev/null; then
    echo "  ✅ 退款事件使用 @TransactionalEventListener"
else
    echo "  ❌ 退款事件必须使用 @TransactionalEventListener"
    REFUND_OK=false
fi
if $REFUND_OK; then
    echo "  ✅ 退款模块检查通过"
fi

# 17. [DASH-001] 运营大屏模块完整性检查
echo ""
echo "[17/21] [DASH-001] 运营大屏模块完整性检查..."
DASH_OK=true
if [ -f "src/main/java/com/pet/module/dashboard/vo/DashboardVO.java" ] && \
   [ -f "src/main/java/com/pet/module/dashboard/service/DashboardService.java" ] && \
   [ -f "src/main/java/com/pet/module/dashboard/service/impl/DashboardServiceImpl.java" ] && \
   [ -f "src/main/java/com/pet/module/dashboard/controller/DashboardController.java" ]; then
    echo "  ✅ 运营大屏模块完整"
else
    echo "  ❌ 运营大屏模块不完整"
    DASH_OK=false
fi
# [ARCH-001] DashboardService 不应注入 Mapper
if grep -qE 'private final [A-Za-z]+Mapper' src/main/java/com/pet/module/dashboard/service/impl/DashboardServiceImpl.java 2>/dev/null; then
    echo "  ❌ DashboardServiceImpl 不应注入 Mapper"
    DASH_OK=false
else
    echo "  ✅ DashboardServiceImpl 无 Mapper 注入"
fi
if $DASH_OK; then
    echo "  ✅ 运营大屏模块检查通过"
fi

# 18. [REPORT-001] 报表导出模块完整性检查
echo ""
echo "[18/21] [REPORT-001] 报表导出模块完整性检查..."
REPORT_OK=true
if [ -f "src/main/java/com/pet/module/dashboard/service/ReportService.java" ] && \
   [ -f "src/main/java/com/pet/module/dashboard/service/impl/ReportServiceImpl.java" ] && \
   [ -f "src/main/java/com/pet/module/dashboard/controller/ReportController.java" ] && \
   [ -f "src/main/java/com/pet/module/dashboard/vo/ReportRowVO.java" ]; then
    echo "  ✅ 报表导出模块完整"
else
    echo "  ❌ 报表导出模块不完整"
    REPORT_OK=false
fi
# [ARCH-001] ReportService 不应注入 Mapper
if grep -qE 'private final [A-Za-z]+Mapper' src/main/java/com/pet/module/dashboard/service/impl/ReportServiceImpl.java 2>/dev/null; then
    echo "  ❌ ReportServiceImpl 不应注入 Mapper"
    REPORT_OK=false
else
    echo "  ✅ ReportServiceImpl 无 Mapper 注入"
fi
# EasyExcel 依赖检查
if grep -q 'easyexcel' pom.xml 2>/dev/null; then
    echo "  ✅ EasyExcel 依赖已添加"
else
    echo "  ❌ EasyExcel 依赖缺失"
    REPORT_OK=false
fi
if $REPORT_OK; then
    echo "  ✅ 报表导出模块检查通过"
fi

# 19. [RBAC-001] RBAC 权限模块完整性检查
echo ""
echo "[19/21] [RBAC-001] RBAC 权限模块完整性检查..."
RBAC_OK=true
if [ -f "src/main/java/com/pet/module/store/entity/Role.java" ] && \
   [ -f "src/main/java/com/pet/module/store/mapper/RoleMapper.java" ] && \
   [ -f "src/main/java/com/pet/module/store/service/RoleService.java" ] && \
   [ -f "src/main/java/com/pet/module/store/service/impl/RoleServiceImpl.java" ] && \
   [ -f "src/main/java/com/pet/module/store/controller/RoleController.java" ] && \
   [ -f "src/main/java/com/pet/common/aspect/PermissionAspect.java" ]; then
    echo "  ✅ RBAC 模块完整"
else
    echo "  ❌ RBAC 模块不完整"
    RBAC_OK=false
fi
# [ARCH-001] PermissionAspect 不应注入 Mapper
if grep -qE 'private final [A-Za-z]+Mapper' src/main/java/com/pet/common/aspect/PermissionAspect.java 2>/dev/null; then
    echo "  ❌ PermissionAspect 不应注入 Mapper"
    RBAC_OK=false
else
    echo "  ✅ PermissionAspect 无 Mapper 注入"
fi
if $RBAC_OK; then
    echo "  ✅ RBAC 权限模块检查通过"
fi

# 20. [DATASCOPE-001] 数据权限检查
echo ""
echo "[20/21] [DATASCOPE-001] 数据权限检查..."
SCOPE_OK=true
if [ -f "src/main/java/com/pet/common/aspect/DataScopeAspect.java" ]; then
    echo "  ✅ DataScopeAspect 已存在"
else
    echo "  ❌ DataScopeAspect 缺失"
    SCOPE_OK=false
fi
# [ARCH-001] DataScopeAspect 不应注入 Mapper
if grep -qE 'private final [A-Za-z]+Mapper' src/main/java/com/pet/common/aspect/DataScopeAspect.java 2>/dev/null; then
    echo "  ❌ DataScopeAspect 不应注入 Mapper"
    SCOPE_OK=false
else
    echo "  ✅ DataScopeAspect 无 Mapper 注入"
fi
# [DB-001] EmployeeService.getByUserId 方法存在性
if grep -q 'getByUserId' src/main/java/com/pet/module/store/service/EmployeeService.java 2>/dev/null; then
    echo "  ✅ EmployeeService.getByUserId 已添加"
else
    echo "  ❌ EmployeeService.getByUserId 缺失"
    SCOPE_OK=false
fi
if $SCOPE_OK; then
    echo "  ✅ 数据权限检查通过"
fi

# 21. [PERM-001] SecurityConfig 权限控制检查
echo ""
echo "[21/21] [PERM-001] SecurityConfig 权限控制检查..."
SEC_OK=true
if grep -q '.requestMatchers.*permitAll' src/main/java/com/pet/common/config/SecurityConfig.java 2>/dev/null; then
    echo "  ✅ SecurityConfig 包含白名单配置"
else
    echo "  ⚠️  SecurityConfig 缺少白名单配置"
    SEC_OK=false
fi
if grep -q '.anyRequest().authenticated()' src/main/java/com/pet/common/config/SecurityConfig.java 2>/dev/null; then
    echo "  ✅ SecurityConfig 要求认证"
else
    echo "  ⚠️  SecurityConfig 未要求认证（permitAll 模式）"
    SEC_OK=false
fi
if $SEC_OK; then
    echo "  ✅ 权限控制检查通过"
fi

echo ""
echo "=========================================="
echo " 验证完成"
echo "=========================================="
