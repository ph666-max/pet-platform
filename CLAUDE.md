# 宠物服务 O2O 平台 — AI 开发指南

## 项目概述

宠物服务 O2O 平台，三端 + 一后端，55 个工作日（11 周）完整交付：
- **用户端 Web**：浏览商品/活体（分类+品牌+价格区间筛选）、购物车、下单、预约服务、配送时间选择、查看寄养日志、评价
- **员工端 Web**：任务看板、订单管理、核销预约、服务执行、完工照上传、寄养日志（饮食/排便/精神状态+视频）、退房结算
- **管理后台 Web**：运营大屏、门店/员工/权限、商品/活体上下架、排班引擎、优惠券、营收报表
- **后端服务**：Spring Boot 3.2.x 单体应用，按业务模块分包

核心业务流程：
```
零售：浏览(分类+品牌+价格区间筛选) → 加购 → 下单 → 选择配送日期+时间段 → 支付 → 配送/自提 → 评价
服务：选择服务 → 选宠物 → 选门店/时段 → 预约下单 → 到店核销 → 服务中 → 完工(上传完工照) → 评价
寄养：预约入住(关联宠物) → 每日日志(饮食/排便/精神状态+视频) → 退房结算(超时费×1.5)
```

### 三端角色与功能清单

#### 普通用户（用户端 – Web端）
- **注册登录与个人中心**：密码一键注册与快速登录
- **宠物健康档案**：绑定宠物（头像、名字、品种、年龄、疫苗接种历史、过敏史等），作为预约服务依据
- **商品浏览与活体选购**：按分类（主粮、玩具、医疗用品）、品牌、价格区间复合筛选；活体一宠一码（芯片号、血统证书、疫苗记录、品相视频）
- **在线下单与预约**：零售购物车结算（多商品+运费+优惠券）；服务预约（选宠物+选服务+选到店时段）
- **订单与支付管理**：订单生命周期跟踪；模拟支付与退款
- **配送信息**：选择送达日期与精准时间段（如上午9:00-11:00）；支持多收货地址
- **售后与互动评价**：商品及服务评价（星级打分+图文评价）

#### 门店员工（管理执行端 – Web端）
- **注册登录**：员工专属账号登录，维护个人资质（高级美容师、持证驯犬师）及工作状态
- **工作台与待办中心**：今日到店取货单、今日美容/洗澡预约列表、当前寄养中宠物状态列表
- **现场服务核销**：验证预约信息+宠物档案并开始服务；完工照上传触发通知
- **寄养期间整备**：每日饮食量、排便情况、精神状态录入，支持上传小视频；退房核对结算（日租×天数+超时费×1.5，口粮费已含在日租金中）
- **订单管理**：实时更新订单状态（待支付→待发货→运输中→待评价→已完成）

#### 平台系统管理员（后台管理系统 - Web端）
- **登录与信息维护**：管理员身份安全登录
- **基础数据与权限管理**：管理门店信息、配置员工账号并分配权限
- **商品与活体资产管理**：商品CRUD+库存+上下架；活体资产入库（芯片号、健康状态、上下架）
- **营销与服务规则配置**：预约排班引擎（设定每日最大接单量）；促销活动管理（满减券、新人券）
- **财务结算与报表分析**：多维度统计（商品销售额、服务预约营收、寄养营收），分析畅销爆款及高利润率服务
- **销售运营大屏**：实时展示今日销售总额、服务预约总数、活体售出数量排行

---

## 技术栈

| 层级 | 技术 | 版本 |
|------|------|------|
| 用户端 | Vue 3 + Element Plus + Pinia | Vue 3.x / Element Plus 2.x |
| 员工端 | Vue 3 + Element Plus + Pinia | Vue 3.x / Element Plus 2.x |
| 管理后台 | Vue 3 + Element Plus + ECharts | Vue 3.x / Element Plus 2.x |
| 后端 | Spring Boot + MyBatis-Plus | Spring Boot 3.2.x |
| 数据库 | MySQL | 8.0 |
| 缓存 | Redis | 7.x |
| 对象存储 | MinIO | latest |
| 消息队列 | RabbitMQ | 3.x |
| 支付 | 模拟支付（开发环境）→ 微信/支付宝（生产环境） | - |
| 搜索 | MySQL 全文索引（初期）→ Elasticsearch（数据量>1万时迁移） | 8.x |

---

## 后端架构：按业务模块分包（防耦合核心策略）

### 传统按层分包的问题

传统 `controller/` `service/` `mapper/` 全部平铺在同一目录：
- 所有 ServiceImpl 都是 `public class`，任何模块都能 `@Autowired` 注入
- 跨模块调 Mapper 成为常态——`BookingService` 直接调 `orderMapper.updateStatus()`
- 一个类注入 5 个 Mapper（如计划书中的 `DashboardService`）被视为正常
- 未来拆微服务时无法识别模块依赖关系

### 正确结构：按业务模块分包

```
pet-server/src/main/java/com/pet/
│
├── common/                           # 全局共享层（不属于任何业务模块）
│   ├── config/
│   │   ├── SecurityConfig.java       # Spring Security + JWT 过滤器链
│   │   ├── RedisConfig.java          # Redis 序列化配置
│   │   ├── RabbitConfig.java         # 延时队列（订单超时取消、券过期）
│   │   ├── MinioConfig.java          # MinIO 客户端
│   │   └── WebSocketConfig.java      # WebSocket 实时推送
│   ├── exception/
│   │   ├── BizException.java         # 业务异常(code, msg)
│   │   ├── ErrorCode.java            # 错误码枚举
│   │   └── GlobalExceptionHandler.java
│   ├── util/
│   │   ├── JwtUtil.java              # JWT 签发/解析
│   │   ├── SnowflakeIdUtil.java      # 雪花ID（全表主键统一使用，不仅是订单号）
│   │   └── MinioUtil.java            # 文件上传/下载/预签名URL
│   ├── dto/PageDTO.java
│   ├── vo/
│   │   ├── Result.java               # {code, msg, data, timestamp}
│   │   └── PageVO.java               # {records, total, page, size}
│   └── annotation/
│       ├── RateLimit.java            # API 防刷
│       └── RequirePermission.java    # RBAC 权限注解
│
├── module/
│   ├── user/                         # ===== 用户模块 =====
│   │   ├── controller/ (AuthController, UserController)
│   │   ├── service/ (AuthService, UserService 接口 + impl/)
│   │   ├── mapper/ (UserMapper, AddressMapper)
│   │   └── entity/ (User, Address)
│   │
│   ├── pet/                          # ===== 宠物档案模块 =====
│   │   ├── controller/PetController.java
│   │   ├── service/PetService.java 接口 + impl/
│   │   ├── mapper/PetMapper.java
│   │   └── entity/Pet.java          # 含 vaccine_history(JSON)、allergy_history
│   │
│   ├── product/                      # ===== 商品模块（商品、活体、分类、SKU） =====
│   │   ├── controller/ (ProductController, LivePetController)
│   │   ├── service/ (ProductService, SkuService, LivePetService 接口 + impl/)
│   │   ├── mapper/ (ProductMapper, SkuMapper, LivePetMapper, CategoryMapper)
│   │   └── entity/
│   │       ├── Product.java          # 含 brand(品牌) 字段，支持分类+品牌+价格区间筛选
│   │       └── LivePet.java          # 含 chip_no(芯片号)、bloodline_cert(血统证书URL)、health_status、vaccine_history(JSON)、video_url(品相视频)
│   │
│   ├── order/                        # ===== 订单模块（订单、购物车、支付） =====
│   │   ├── controller/ (OrderController, CartController)
│   │   ├── service/ (OrderService, CartService 接口 + impl/)
│   │   ├── mapper/ (OrderMapper, OrderItemMapper, CartItemMapper)
│   │   ├── entity/
│   │   ├── enums/
│   │   │   ├── OrderStatusEnum.java       # 订单状态机基类
│   │   │   ├── RetailOrderStatusEnum.java # 零售状态流转
│   │   │   └── ServiceOrderStatusEnum.java# 服务状态流转
│   │   └── event/ (OrderCreatedEvent, OrderPaidEvent, OrderCancelledEvent)
│   │
│   ├── payment/                      # ===== 支付模块（新增） =====
│   │   ├── controller/PayController.java      # 支付回调（对内）
│   │   ├── service/
│   │   │   ├── PayService.java                # 接口：统一下单、查询、退款
│   │   │   ├── PaymentGateway.java            # 支付网关抽象接口
│   │   │   └── impl/
│   │   │       ├── MockPayGatewayImpl.java    # 模拟支付（Day1 联调用）
│   │   │       ├── WxPayGatewayImpl.java      # 微信支付（生产）
│   │   │       └── PayServiceImpl.java
│   │   ├── entity/ (PayOrder, RefundOrder)
│   │   └── enums/ (PayStatusEnum, PayTypeEnum)
│   │
│   ├── booking/                      # ===== 服务预约模块 =====
│   │   ├── controller/BookingController.java
│   │   ├── service/ (BookingService 接口 + impl/)
│   │   ├── mapper/ServiceBookingMapper.java
│   │   └── entity/ServiceBooking.java
│   │
│   ├── foster/                       # ===== 寄养模块 =====
│   │   ├── controller/FosterController.java
│   │   ├── service/ (FosterService 接口 + impl/)
│   │   ├── mapper/ (FosterRecordMapper, FosterLogMapper)
│   │   └── entity/
│   │       ├── FosterRecord.java
│   │       └── FosterLog.java        # 含 food_amount(饮食量)、stool_status(排便情况)、spirit_status(精神状态)、video_url(视频URL)
│   │
│   ├── store/                        # ===== 门店 + 员工模块 =====
│   │   ├── controller/ (StoreController, EmployeeController)
│   │   ├── service/ (StoreService, EmployeeService 接口 + impl/)
│   │   ├── mapper/
│   │   └── entity/
│   │       ├── Store.java
│   │       └── Employee.java         # 含 qualification(资质描述)、work_status(在岗/休息/请假)
│   │
│   ├── schedule/                     # ===== 排班模块（从 marketing 移出，独立模块） =====
│   │   ├── controller/ScheduleController.java
│   │   ├── service/
│   │   │   ├── ScheduleService.java          # 接口
│   │   │   └── impl/ScheduleServiceImpl.java # 排班引擎核心逻辑
│   │   ├── mapper/ScheduleMapper.java
│   │   └── entity/ (ScheduleTemplate, ScheduleInstance)
│   │
│   ├── marketing/                    # ===== 营销模块（仅优惠券） =====
│   │   ├── controller/CouponController.java
│   │   ├── service/ (CouponService 接口 + impl/)
│   │   ├── mapper/
│   │   └── entity/
│   │
│   ├── logistics/                    # ===== 物流/配送模块（新增） =====
│   │   ├── controller/DeliveryController.java
│   │   ├── service/ (DeliveryService 接口 + impl/)
│   │   ├── mapper/
│   │   └── entity/ (DeliveryTemplate, DeliveryRecord)
│   │
│   ├── notification/                 # ===== 消息通知模块（新增） =====
│   │   ├── service/
│   │   │   ├── NotificationService.java     # 接口
│   │   │   ├── MessageChannel.java          # 渠道抽象（短信/订阅消息/推送/WebSocket）
│   │   │   └── impl/
│   │   │       ├── NotificationServiceImpl.java
│   │   │       ├── SmsChannelImpl.java
│   │   │       └── WebSocketChannelImpl.java
│   │   └── entity/Notification.java
│   │
│   ├── review/                       # ===== 评价模块 =====
│   │   ├── controller/ReviewController.java
│   │   ├── service/ReviewService.java 接口 + impl/
│   │   ├── mapper/ReviewMapper.java
│   │   └── entity/Review.java
│   │
│   └── dashboard/                    # ===== 运营大屏模块 =====
│       ├── controller/DashboardController.java
│       ├── service/DashboardService.java 接口 + impl/
│       └── vo/ (DashboardVO — 大屏专用读模型，不直接映射业务实体表)
│
└── event/                            # 跨模块事件监听器
    ├── OrderEventSubscriber.java     # 订单事件 → 通知、预约状态同步
    └── BookingEventSubscriber.java   # 预约事件 → 员工工作量统计
```

---

## 后端模块间通信规则（防耦合铁律）

### 规则 1：每个模块的 Service 接口是该模块唯一的对外契约

```java
// ✅ 正确：Order 模块调 Product 模块的 SkuService 接口
@Service
public class OrderServiceImpl implements OrderService {
    private final SkuService skuService;  // 注入接口，不是 Mapper

    public OrderVO createOrder(OrderCreateDTO dto) {
        skuService.deductStock(dto.getSkuId(), dto.getQuantity());
        // ...
    }
}

// ❌ 错误：直接注入别的模块的 Mapper
@Service
public class OrderServiceImpl implements OrderService {
    private final SkuMapper skuMapper;  // 绕过 Product 模块的契约
}
```

### 规则 2：禁止上帝服务

一个 ServiceImpl 注入超过 **5 个**依赖就该拆。如果注入的是 Mapper 而非 Service 接口，超过 **3 个**就该拆。

```java
// ❌ 错误：DashboardService 注入了 4 个 Mapper + RedisTemplate
@Service
public class DashboardServiceImpl implements DashboardService {
    @Autowired private OrderMapper orderMapper;
    @Autowired private BookingMapper bookingMapper;
    @Autowired private LivePetMapper livePetMapper;
    @Autowired private FosterRecordMapper fosterMapper;
    @Autowired private RedisTemplate<String, Object> redisTemplate;
}
// 一旦 order 表改字段、booking 表改结构，这个类全要改。

// ✅ 正确：DashboardService 通过各模块 Service 接口获取数据
// 或者为 Dashboard 建立独立的统计汇总表（推荐），不走实时 Join 业务表
@Service
public class DashboardServiceImpl implements DashboardService {
    private final OrderService orderService;
    private final BookingService bookingService;
}
```

### 规则 3：跨模块写操作，用 @TransactionalEventListener 代替 @EventListener

**这是文档评审中发现的致命 Bug**。如果使用 `@EventListener` 并在支付成功后发布事件，但支付事务回滚了，事件已经被消费（通知发出去了、库存扣了），数据不一致。

```java
// ❌ 错误：@EventListener 在事务提交前执行，事务回滚后事件不可逆
@Component
public class OrderEventSubscriber {
    @EventListener
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onOrderPaid(OrderPaidEvent event) {
        // 如果主事务回滚，这里的数据已经是脏的
        notificationService.send(...);
    }
}

// ✅ 正确：@TransactionalEventListener 在事务提交后才执行
// 如果主事务回滚，事件不会触发，不会产生脏数据
@Component
public class OrderEventSubscriber {
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrderPaid(OrderPaidEvent event) {
        // 到这里订单数据已落库，即使通知发送失败也不影响订单
        Order order = event.getOrder();
        if (order.getType() == 2) {
            bookingService.updateStatusByOrderId(order.getId(), 1);
        }
        notificationService.send(order.getUserId(), "订单支付成功",
            Map.of("orderNo", order.getOrderNo()));
    }

    // 最终一致性场景用异步 + AFTER_COMMIT
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrderPaidAsync(OrderPaidEvent event) {
        // 统计员工工作量、发送短信等非关键链路
        employeeWorkLogService.record(event.getOrder());
    }
}
```

**事件类型选择指南：**

| 场景 | 机制 | 示例 |
|------|------|------|
| 强一致性（预约下单必须同时创建订单） | 在同一个 `@Transactional` 内顺序调用，不通过事件 | BookingService 调 OrderService.createOrder() |
| 最终一致性（支付后发通知） | `@TransactionalEventListener(AFTER_COMMIT)` | 支付成功 → 发订阅消息 |
| 异步非关键（统计、日志） | `@Async` + `@TransactionalEventListener(AFTER_COMMIT)` | 支付成功 → 更新销量统计 |

### 规则 4：库存扣减的完整回滚链路

**这是文档评审中发现的第二个致命 Bug**。Redis Lua 扣减成功后，数据库插入失败时必须回滚 Redis。

```java
// BookingServiceImpl.java
@Transactional
public BookingVO createBooking(BookingCreateDTO dto) {
    String slotKey = String.format("booking:slot:%d:%s:%s",
        dto.getStoreId(), dto.getBookingDate(), dto.getTimeStart());

    // 1. Redis Lua 原子扣减
    Long result = redisTemplate.execute(luaScript,
        Collections.singletonList(slotKey), String.valueOf(maxCapacity));
    if (result == null || result < 0) {
        throw new BizException("该时段已约满");
    }

    try {
        // 2. 数据库插入预约记录
        ServiceBooking booking = new ServiceBooking();
        // ... 设置属性 ...
        bookingMapper.insert(booking);

        return convertToVO(booking);

    } catch (DuplicateKeyException e) {
        // 3. 唯一索引冲突 → 回滚 Redis
        redisTemplate.opsForValue().increment(slotKey);
        throw new BizException("该时段已被抢占，请刷新后重试");
    } catch (Exception e) {
        // 4. 其他任何异常 → 回滚 Redis
        redisTemplate.opsForValue().increment(slotKey);
        throw new BizException("预约失败，请稍后重试");
    }
}
```

### 规则 5：Controller 层职责边界

```java
// ✅ 正确
@RestController
@RequestMapping("/api/v1/bookings")
public class BookingController {
    private final BookingService bookingService;

    @PostMapping
    public Result<BookingVO> create(@Valid @RequestBody BookingCreateDTO dto) {
        return Result.ok(bookingService.createBooking(dto));
    }
    // Controller 绝不写：业务 if/else、金额计算、状态流转、try-catch 吞异常
}
```

### 规则 6：解决循环依赖

```
A 模块需要调 B，B 模块也需要调 A：
  1. 提取公共逻辑到 common/ 下的共享 Service
  2. 用事件机制打断循环（A 发事件 → B 监听；B 发事件 → A 监听）
  3. 最差方案：@Lazy 注解，但说明设计有问题，优先前两种
```

---

## 订单状态机：零售与服务拆分（修正原文档混用问题）

原文档把"运输中"和"服务中"合并为 `IN_TRANSIT_OR_SERVICE(30)`，导致零售物流和服务核销的后续分支完全不同。**必须拆分**。

```java
// 订单类型枚举
public enum OrderTypeEnum {
    RETAIL(1, "零售订单"),
    SERVICE(2, "服务订单"),
    FOSTER(3, "寄养订单");

    private final int code;
    private final String desc;

    OrderTypeEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public int getCode() { return code; }
    public String getDesc() { return desc; }
}

// 统一状态码定义（兼容订单表 status 字段）
public enum OrderStatusEnum {
    PENDING_PAYMENT(10, "待支付"),
    PENDING_SHIP_OR_ARRIVAL(20, "待发货(零售)/待到店(服务)"),
    IN_TRANSIT_OR_SERVICE(30, "运输中(零售)/服务中(服务)"),
    PENDING_REVIEW(40, "待评价"),
    COMPLETED(50, "已完成"),
    CANCELLED(99, "已取消");
    // ...
}

// 零售订单状态流转
public enum RetailOrderStatusTransition {
    // 10→20→30→40→50  或  10→99  或 20→99
    static {
        TRANSITIONS.put(10, List.of(20, 99));
        TRANSITIONS.put(20, List.of(30, 99));
        TRANSITIONS.put(30, List.of(40));
        TRANSITIONS.put(40, List.of(50));
    }
}

// 服务订单状态流转（与零售不同！）
public enum ServiceOrderStatusTransition {
    // 10→20→30→40→50  或  10→99 或 20→99（服务比零售多了核销前取消的可能）
    static {
        TRANSITIONS.put(10, List.of(20, 99));
        TRANSITIONS.put(20, List.of(30, 99));  // 待到店 → 服务中 或 取消
        TRANSITIONS.put(30, List.of(40));       // 服务中 → 待评价
        TRANSITIONS.put(40, List.of(50));       // 待评价 → 已完成
    }
}

// 使用：根据订单 type 选择不同的状态机
public static boolean canTransition(int orderType, int from, int to) {
    if (orderType == OrderTypeEnum.RETAIL.getCode()) return RetailOrderStatusTransition.canTransition(from, to);
    if (orderType == OrderTypeEnum.SERVICE.getCode() || orderType == OrderTypeEnum.FOSTER.getCode()) return ServiceOrderStatusTransition.canTransition(from, to);
    return false;
}
```

---

## 支付模块设计（新增）

### 支付网关抽象

```java
// PaymentGateway.java — 支付渠道抽象
public interface PaymentGateway {
    /** 统一下单，返回预支付信息 */
    UnifiedOrderResult unifiedOrder(UnifiedOrderRequest request);

    /** 查询支付结果 */
    PayQueryResult query(String transactionId);

    /** 退款 */
    RefundResult refund(RefundRequest request);

    /** 验签回调 */
    boolean verifyCallback(Map<String, String> params);
}

// 开发环境使用 MockPayGatewayImpl，直接标记支付成功
// 生产环境对接 WxPayGatewayImpl / AliPayGatewayImpl
```

### 支付回调幂等性

```java
// PayController.java
@PostMapping("/callback/wx")
public String wxCallback(@RequestBody String xmlBody) {
    // 1. 验签
    if (!wxPayGateway.verifyCallback(params)) return fail("签名错误");
    // 2. 幂等：根据 transaction_id 查是否已处理
    PayOrder exist = payOrderMapper.selectByTransactionId(params.get("transaction_id"));
    if (exist != null) return success(); // 已处理，直接返回
    // 3. 更新订单状态
    orderService.payOrder(exist.getOrderId(), PayTypeEnum.WX_PAY.getCode());
    return success();
}
```

---

## 消息通知模块设计（新增）

```java
// NotificationService.java
public interface NotificationService {
    /** 发送通知（自动选择渠道） */
    void send(Long userId, String title, String content, Map<String, Object> extra);

    /** 按业务场景发送 */
    void sendOrderPaid(Order order);
    void sendServiceFinished(ServiceBooking booking);
    void sendFosterDailyLog(FosterRecord record, DailyLog log);
}

// 渠道实现：
// SmsChannelImpl      → 阿里云/腾讯云短信（预约提醒、核销通知）
// SubscribeMsgChannelImpl → 微信订阅消息（服务完工通知）
// WebSocketChannelImpl  → 员工端实时推送（新预约、新订单）
// InAppChannelImpl      → 站内信（优惠券到期提醒）
```

---

## 文件上传：MinIO 预签名 URL 直传（修正原文档缺失）

**原文档没有明确上传流程。MinIO 文件不应经过后端转发（浪费带宽），而应使用预签名 URL 直传。**

```
前端流程：
1. 用户选择文件
2. 前端调 GET /api/v1/files/presigned-url?filename=cat001.jpg&contentType=image/jpeg
3. 后端生成 MinIO 预签名 URL，返回：
   {
     "uploadUrl": "http://minio:9000/pet-platform/2026/05/cat001.jpg?X-Amz-...",
     "objectKey": "2026/05/cat001.jpg",
     "accessUrl": "https://cdn.pet-platform.com/pet-platform/2026/05/cat001.jpg"
   }
4. 前端直接用 uploadUrl 做 PUT 请求上传文件到 MinIO
5. 前端提交表单时只传 objectKey，后端存路径即可
```

```java
// MinioUtil.java
public PresignedUrlVO generatePresignedUrl(String filename, String contentType) {
    String objectKey = generateObjectKey(filename); // 按日期分目录
    String uploadUrl = minioClient.getPresignedObjectUrl(
        GetPresignedObjectUrlArgs.builder()
            .method(Method.PUT)
            .bucket(bucketName)
            .object(objectKey)
            .expiry(10, TimeUnit.MINUTES)
            .extraQueryParams(Map.of("Content-Type", contentType))
            .build());
    String accessUrl = cdnDomain + "/" + bucketName + "/" + objectKey;
    return new PresignedUrlVO(uploadUrl, objectKey, accessUrl);
}
```

### 图片处理要求
- 用户头像：上传后生成 200×200 缩略图
- 商品图：限制宽度 1200px，压缩质量 85%
- 完工照/寄养日志：原图保存 + 缩略图供列表展示
- 活体视频：存储于 MinIO，前端使用 HLS 切片或分段加载

---

## 文件上传校验规则

- **类型白名单**：`jpg|jpeg|png|gif|mp4|pdf`（服务端必须二次校验 MIME，不能只信赖前端 `accept` 属性）
- **大小限制**：图片 ≤ 10MB，视频 ≤ 50MB（Nginx `client_max_body_size 50m`）
- **数量限制**：完工照 1~6 张，评价附图 0~9 张
- **文件名**：服务端重命名为 `yyyy/MM/uuid.ext` 格式，防止路径遍历攻击

---

## RBAC 权限设计（新增）

### 数据模型

```sql
-- 角色表（关联权限编码数组）
CREATE TABLE `roles` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `name` VARCHAR(50) NOT NULL,
    `permissions` JSON NOT NULL COMMENT '["product:create","product:edit","order:view"]',
    `status` TINYINT DEFAULT 1
);

-- 管理员角色关联
CREATE TABLE `admin_roles` (
    `admin_id` BIGINT NOT NULL,
    `role_id` BIGINT NOT NULL,
    PRIMARY KEY (`admin_id`, `role_id`)
);
```

### 权限编码体系

| 模块 | 权限编码 | 说明 |
|------|----------|------|
| 商品 | `product:view`, `product:create`, `product:edit`, `product:delete`, `product:shelve` | 查看/新增/编辑/删除/上下架 |
| 订单 | `order:view`, `order:ship`, `order:refund` | 查看/发货/退款 |
| 员工 | `employee:view`, `employee:create`, `employee:edit` | 查看/新增/编辑 |
| 门店 | `store:view`, `store:edit` | 查看/编辑 |
| 排班 | `schedule:view`, `schedule:edit` | 查看/编辑排班 |
| 财务 | `finance:view`, `finance:export` | 查看营收/导出报表 |
| 系统 | `system:admin`, `system:role`, `system:log` | 管理员/角色/操作日志 |

### 接口鉴权

```java
// RequirePermission.java
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RequirePermission {
    String value(); // 如 "product:delete"
}

// Controller 中使用
@DeleteMapping("/{id}")
@RequirePermission("product:delete")
public Result<Void> delete(@PathVariable Long id) {
    productService.delete(id);
    return Result.ok();
}
```

### 数据权限

员工端默认只显示本门店数据，管理后台不限制：

```java
// EmployeeServiceImpl.java
public List<BookingVO> getTodayBookings(Long employeeId) {
    Employee employee = employeeMapper.selectById(employeeId);
    // 员工只能看自己门店的数据
    return bookingMapper.selectByStoreIdAndDate(employee.getStoreId(), LocalDate.now());
}
```

### 前端权限控制

- **路由守卫**：`router.beforeEach` 中根据角色动态添加可访问路由
- **菜单可见性**：侧边栏根据 `permissions` 数组 `v-if` 控制
- **按钮权限**：`v-if="hasPermission('product:delete')"` 指令控制

---

## 数据库设计规则

### 通用规范

| 项目 | 规则 | 反例 |
|------|------|------|
| 主键 | `BIGINT` + 雪花算法（全表统一，不依赖自增 ID） | UUID 做主键 ❌ |
| 表名 | 小写下划线，复数 | `service_bookings` ✅ `ServiceBooking` ❌ |
| 金额 | `DECIMAL(10,2)` | `FLOAT/DOUBLE` ❌ |
| 状态 | `TINYINT` + COMMENT 枚举值 | 状态用 `VARCHAR` ❌ |
| 时间 | `DATETIME` | 跨时区用 `TIMESTAMP` |
| JSON列 | 只存不查的聚合数据 | JSON 列做 WHERE 条件 ❌ |
| 逻辑删除 | `is_deleted TINYINT DEFAULT 0` + `idx_deleted` | 物理删除导致历史订单关联丢失 ❌ |
| 索引 | WHERE/JOIN/ORDER BY 字段必加 | 全表扫描 ❌ |

### 逻辑删除（修正原文档缺失）

**所有核心业务表必须加 `is_deleted` 字段**。商品下架、用户注销、宠物档案删除如果物理删除，会导致历史订单关联丢失。

```sql
-- 以下表必须添加：
ALTER TABLE `users` ADD COLUMN `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除';
ALTER TABLE `products` ADD COLUMN `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除';
ALTER TABLE `live_pets` ADD COLUMN `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除';
ALTER TABLE `pets` ADD COLUMN `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除';
-- 所有查询必须加 WHERE is_deleted = 0，由 MyBatis-Plus @TableLogic 自动处理
```

### 关键表约束

```sql
-- users 表：password 必须 NOT NULL（支持密码登录，非纯第三方）
`password` VARCHAR(255) NOT NULL COMMENT '加密密码(BCrypt)'

-- live_pets 表：必须加 store_id
ALTER TABLE `live_pets` ADD COLUMN `store_id` INT NOT NULL COMMENT '所属门店' AFTER `product_id`;

-- service_bookings 表：防超卖唯一索引
UNIQUE KEY `uk_store_date_time` (`store_id`, `booking_date`, `booking_time_start`)

-- orders 表：配送时间选择（零售订单）
ALTER TABLE `orders` ADD COLUMN `delivery_date` DATE COMMENT '期望送达日期';
ALTER TABLE `orders` ADD COLUMN `delivery_time_slot` VARCHAR(20) COMMENT '期望送达时间段(如 09:00-11:00)';

-- pets 表：宠物健康档案扩展字段
ALTER TABLE `pets` ADD COLUMN `vaccine_history` JSON COMMENT '疫苗接种历史[{"name":"狂犬疫苗","date":"2024-01-15","hospital":"XX宠物医院"}]';
ALTER TABLE `pets` ADD COLUMN `allergy_history` VARCHAR(500) DEFAULT NULL COMMENT '过敏史描述';

-- live_pets 表：活体一宠一码扩展字段
ALTER TABLE `live_pets` ADD COLUMN `chip_no` VARCHAR(50) DEFAULT NULL COMMENT '芯片号(一宠一码)';
ALTER TABLE `live_pets` ADD COLUMN `bloodline_cert` VARCHAR(255) DEFAULT NULL COMMENT '血统证书图片URL';
ALTER TABLE `live_pets` ADD COLUMN `health_status` VARCHAR(255) DEFAULT NULL COMMENT '健康状态描述';
ALTER TABLE `live_pets` ADD COLUMN `video_url` VARCHAR(255) DEFAULT NULL COMMENT '品相视频URL';

-- employees 表：员工资质扩展字段
ALTER TABLE `employees` ADD COLUMN `qualification` VARCHAR(100) DEFAULT NULL COMMENT '资质描述(如:高级美容师,持证驯犬师)';
ALTER TABLE `employees` ADD COLUMN `work_status` TINYINT NOT NULL DEFAULT 1 COMMENT '工作状态: 1在岗 2休息 3请假';

-- products 表：品牌字段（支持分类+品牌+价格区间筛选）
ALTER TABLE `products` ADD COLUMN `brand` VARCHAR(50) DEFAULT NULL COMMENT '品牌';

-- foster_logs 表：寄养日志扩展字段
ALTER TABLE `foster_logs` ADD COLUMN `food_amount` VARCHAR(50) DEFAULT NULL COMMENT '饮食量(如:正常/偏少/偏多)';
ALTER TABLE `foster_logs` ADD COLUMN `stool_status` VARCHAR(50) DEFAULT NULL COMMENT '排便情况(如:正常/偏软/腹泻)';
ALTER TABLE `foster_logs` ADD COLUMN `spirit_status` VARCHAR(50) DEFAULT NULL COMMENT '精神状态(如:活泼/一般/萎靡)';
ALTER TABLE `foster_logs` ADD COLUMN `video_url` VARCHAR(255) DEFAULT NULL COMMENT '小视频URL';

-- 运费模板表（新增）
CREATE TABLE `delivery_templates` (
    `id` BIGINT PRIMARY KEY,
    `name` VARCHAR(50) NOT NULL COMMENT '模板名',
    `type` TINYINT NOT NULL COMMENT '1包邮 2按件数 3按重量',
    `first_unit` INT COMMENT '首件/首重',
    `first_fee` DECIMAL(8,2) COMMENT '首费',
    `continue_unit` INT COMMENT '续件/续重',
    `continue_fee` DECIMAL(8,2) COMMENT '续费',
    `is_deleted` TINYINT DEFAULT 0
);
```

---

## API 设计规范

### URL 版本控制（修正原文档缺失）

所有 API 路径加 `/api/v1/` 前缀，三端共用一套后端，未来迭代时通过 `/api/v2/` 做版本隔离。

```
GET  /api/v1/products                   # 商品列表
POST /api/v1/orders                     # 创建订单
POST /api/v1/bookings                   # 创建预约
```

### RESTful 风格

- GET 查、POST 增、PUT 改、DELETE 删
- 复数 URL：`/api/v1/orders`, `/api/v1/pets`
- 子资源：`/api/v1/orders/{id}/pay`, `/api/v1/bookings/{id}/checkin`

### 配送时间选择

用户下单时可选择期望送达日期与精准时间段：
```
GET /api/v1/delivery/time-slots?date=2026-05-25
返回可选时间段：
[
  {"slot": "09:00-11:00", "available": true},
  {"slot": "11:00-13:00", "available": true},
  {"slot": "14:00-16:00", "available": false},
  {"slot": "16:00-18:00", "available": true}
]
```

### 统一响应格式

```json
{
  "code": 200,
  "msg": "success",
  "data": {},
  "timestamp": 1716566400000
}
```

### 分页响应

```json
{
  "code": 200,
  "msg": "success",
  "data": { "records": [], "total": 100, "page": 1, "size": 20 }
}
```

---

## 前端架构：设计令牌体系（防难看的核心策略）

### CSS 变量：定义一次，全局使用

三个前端项目各自在 `src/assets/variables.css` 中定义，`main.js` 中 `import './assets/variables.css'`：

```css
:root {
  /* ===== 品牌色 ===== */
  --color-primary: #409EFF;
  --color-primary-light: #66B1FF;
  --color-primary-dark: #337ECC;
  --color-success: #67C23A;
  --color-warning: #E6A23C;
  --color-danger: #F56C6C;
  --color-price: #FF4444;

  /* ===== 文字色 ===== */
  --text-primary: #303133;
  --text-regular: #606266;
  --text-secondary: #909399;
  --text-placeholder: #C0C4CC;

  /* ===== 背景色 ===== */
  --bg-page: #F5F7FA;
  --bg-card: #FFFFFF;
  --bg-stripe: #FAFAFA;

  /* ===== 边框 ===== */
  --border-color: #EBEEF5;
  --border-radius-sm: 4px;
  --border-radius-md: 8px;
  --border-radius-lg: 12px;
  --border-radius-round: 50%;

  /* ===== 间距(基于4px体系) ===== */
  --spacing-xs: 4px;   --spacing-sm: 8px;   --spacing-md: 12px;
  --spacing-base: 16px; --spacing-lg: 20px;  --spacing-xl: 24px;
  --spacing-xxl: 32px;

  /* ===== 字号 ===== */
  --font-xs: 12px;  --font-sm: 13px;  --font-base: 14px;
  --font-md: 16px;  --font-lg: 18px;  --font-xl: 20px;
  --font-xxl: 24px;  --font-title: 28px;

  /* ===== 字重 ===== */
  --weight-normal: 400; --weight-medium: 500;
  --weight-semibold: 600; --weight-bold: 700;

  /* ===== 阴影 ===== */
  --shadow-sm: 0 1px 2px rgba(0,0,0,0.06);
  --shadow-md: 0 4px 12px rgba(0,0,0,0.08);
  --shadow-lg: 0 8px 24px rgba(0,0,0,0.12);
  --shadow-modal: 0 16px 48px rgba(0,0,0,0.15);

  /* ===== 动画 ===== */
  --transition-fast: 0.15s ease;
  --transition-normal: 0.3s ease;
  --transition-slow: 0.5s ease;

  /* ===== 组件级令牌 ===== */
  --navbar-height: 46px;
  --tabbar-height: 50px;
  --card-gap: 12px;
}
```

**强制规则：组件 CSS 只用 `var(--xxx)`，绝不写裸值。** 后续换主题只需改一个文件。

### 每个数据组件必须处理四种状态

```
┌──────────────────────────────────────────────┐
│  loading  →  骨架屏（不是空白！）              │
│  empty    →  <el-empty>                        │
│  error    →  错误提示 + 重试按钮               │
│  success  →  正常数据展示                      │
│                                              │
│  首次加载 = loading + 骨架屏                   │
│  有数据后刷新 = 保留旧数据 + 顶部小菊花        │
│  操作失败 = Toast 提示，不跳空白页             │
└──────────────────────────────────────────────┘
```

具体实现：
```vue
<template>
  <div class="page">
    <el-skeleton v-if="loading && !list.length" :rows="5" animated />
    <el-empty v-else-if="error" description="加载失败">
      <el-button type="primary" @click="fetchData">重试</el-button>
    </el-empty>
    <el-empty v-else-if="!list.length" description="暂无数据" />
    <div v-else>
      <div v-for="item in list" :key="item.id">...</div>
    </div>
  </div>
</template>
```

### 桌面端规则（用户端 + 员工端 + 管理后台，Element Plus 组件）

1. 所有表格必加 `el-pagination`、搜索框、`sortable`
2. 表单弹窗（新增/编辑）宽 `520px`，确定按钮 `loading` 防重复提交
3. 详情弹窗宽 `780px`，用 `el-descriptions`
4. 危险操作必须 `ElMessageBox.confirm()` 二次确认
5. ECharts 配色统一：`['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#909399']`
6. 响应式断点：1920px 正常，1366px 等比缩放，<1366px 菜单折叠
7. 图片使用 `el-image` + `lazy` 属性 + 设 width/height 占位防 CLS
8. 表单校验 `el-form` + `rules`，错误红色提示在输入框下方
9. 列表→详情返回保留滚动位置：`meta: { keepAlive: true }`
10. 长列表分页加载，禁止一次性渲染 200+ 条 DOM

### API 封装规范

```js
// api/order.js — 一个模块一个文件
import request from '@/utils/request'
export function getOrderList(params) { return request({ url: '/v1/orders', method: 'get', params }) }
export function createOrder(data)  { return request({ url: '/v1/orders', method: 'post', data }) }
export function payOrder(id, type) { return request({ url: `/v1/orders/${id}/pay`, method: 'post', data: { payType: type } }) }
```

- **禁止**在 `.vue` 文件中直接 `import axios from 'axios'`
- `request.js` 拦截器统一处理：Token 注入、401 跳登录、`code !== 200` 弹错误

### 前端路由规范

```js
{ path: '/orders', name: 'order-list', component: () => import('@/views/order/List.vue'), meta: { keepAlive: true } }
{ path: '/orders/:id', name: 'order-detail', component: () => import('@/views/order/Detail.vue'), meta: { keepAlive: false } }
```
- 列表页 `keepAlive: true`，详情页 `false`
- 路由守卫：未登录 → `/login`，Token 过期 → 清除并提示
- 员工端/管理后台根据权限动态注册路由

---

## 部署与运维架构（新增）

### 部署拓扑

```
                   ┌──────────┐
                   │  Nginx   │ :80/:443
                   └────┬─────┘
                        │
          ┌─────────────┼─────────────┐
          │             │             │
    ┌─────▼─────┐ ┌────▼────┐ ┌─────▼─────┐
    │ /user/    │ │ /emp/   │ │ /admin/   │
    │ 静态文件   │ │ 静态文件 │ │ 静态文件   │
    └───────────┘ └─────────┘ └───────────┘
          │             │             │
          └─────────────┼─────────────┘
                        │ /api/v1/
                  ┌─────▼─────┐
                  │  Backend  │ :8080
                  │ Spring Boot│
                  └──┬──┬──┬──┘
                     │  │  │
              ┌──────┘  │  └──────┐
              ▼         ▼         ▼
         ┌────────┐ ┌──────┐ ┌─────────┐
         │ MySQL  │ │Redis │ │ RabbitMQ│
         │ :3306  │ │:6379 │ │ :5672   │
         └────────┘ └──────┘ └─────────┘
              ▼
         ┌────────┐
         │ MinIO  │ :9000 (API) :9001 (Console)
         └────────┘
```

### Docker Compose 服务栈

```yaml
services:
  mysql:    image: mysql:8.0       # 主库 + 从库(生产)
  redis:    image: redis:7-alpine   # 缓存 + 分布式锁
  rabbitmq: image: rabbitmq:3-management  # 延时队列 + 异步任务
  minio:    image: minio/minio      # 对象存储
  backend:  build: ./pet-server    # Spring Boot
  nginx:    image: nginx:alpine    # 反向代理 + 静态文件
```

### Nginx 关键配置

```nginx
server {
    listen 80;
    server_name pet-platform.local;
    client_max_body_size 50m;  # 文件上传限制

    # 三端静态文件
    location /         { root /usr/share/nginx/html/user; try_files $uri /index.html; }
    location /employee { alias /usr/share/nginx/html/employee; try_files $uri /employee/index.html; }
    location /admin    { alias /usr/share/nginx/html/admin; try_files $uri /admin/index.html; }

    # API 反向代理（末尾 / 正确去掉前缀）
    location /api/ {
        proxy_pass http://backend:8080/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        # WebSocket
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection "upgrade";
    }

    # MinIO 文件直链
    location /files/ { proxy_pass http://minio:9000/; }
}
```

### 日志规范

```yaml
# application.yml
logging:
  level:
    com.pet: DEBUG
    com.pet.module: INFO
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n"
```

- **绝不打印密码、Token、手机号（脱敏为 `138****1234`）**

### 代码分支规范 (Trunk Based)

```
main ← feature/phase1-auth
    ← feature/phase2-order
    ← feature/phase3-booking
```

- `main` 始终可部署
- 每个 Phase 开 `feature/phaseX-xxx` 分支
- 合并前通过代码评审

---

## 安全规则

- 密码 BCrypt 加密，**日志绝不打印密码、Token、手机号**（脱敏为 `138****1234`）
- JWT 24h 过期，Secret 从环境变量注入（不硬编码）
- SQL 全部 MyBatis-Plus 参数化查询，**禁止字符串拼接**
- 文件上传：类型白名单 + 服务端 MIME 校验 + 大小限制 50MB
- API 防刷：登录/领券/下单加 `@RateLimit` 注解（基于 Redis 计数器实现）
- CORS 仅允许配置的域名

---

## 编码规范（UTF-8 全链路防乱码铁律）

乱码的根因是编码链路中某一环不是 UTF-8。以下规则确保全链路一致：

### 后端 Spring Boot

```yaml
# application.yml 必须包含以下配置（已内置，切勿删除）
server:
  tomcat:
    uri-encoding: UTF-8
spring:
  servlet:
    encoding:
      charset: UTF-8
      enabled: true
      force: true          # 强制请求编码
      force-response: true # 强制响应编码
```

### 数据库 MySQL

```sql
-- 建库
CREATE DATABASE xxx DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
-- 建表
CREATE TABLE xxx (...) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

### JDBC 连接串

```
jdbc:mysql://host:3306/db?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai
```

### 前端

- `index.html` 必须有 `<meta charset="UTF-8" />`
- API 请求头 `Content-Type: application/json`（axios 默认已是）
- 新建 `.vue`、`.js`、`.sql` 文件时确保编辑器保存为 UTF-8 编码

### 新建表 Checklist

每次新建数据库表时自检：
- [ ] DDL 包含 `DEFAULT CHARSET=utf8mb4`
- [ ] 种子数据 INSERT 的中文字符串是 UTF-8 编码
- [ ] API 响应中文正常（curl 抓包验证）

---

## 开发阶段与详细排期（55 个工作日，11 周）

### 排期设计原则

- **每个 Phase 末尾预留 1 天 Buffer + 1 天验收**，全周期共 5 天 Buffer
- **Phase 7 从 5 天扩展到 10 天**（联调+基础安全检查+本地部署+回归测试）
- **每个 Phase 的第 1 天为接口设计日**：前后端 + 产品冻结接口契约
- **RBAC 基础表提前到 Phase 1**（否则 Phase 3 员工端只能硬编码权限）
- **支付模块独立**：Phase 2 先用模拟支付，生产支付在 Phase 7 前接入

### Phase 1：基础架构 + 用户认证 + 宠物档案 + 商品管理（10 天）

| 天 | 后端 | 前端 | 联调/其他 |
|----|------|------|-----------|
| **D1** | 项目骨架：Spring Boot + 按业务分包 + common 模块 + Docker Compose + 建表（users, addresses, pets, roles, permissions） | 三端 Vite 初始化 + variables.css + request.js + 路由框架 | 接口规范对齐会（URL 版本 `/api/v1/`、响应格式） |
| **D2** | 用户模块：AuthService(注册/登录/BCrypt/JWT) + UserService(个人信息/地址 CRUD) + Swagger 文档 | 管理后台 Layout + 用户端 Web 登录/注册页 | 后端自测认证接口 |
| **D3** | 宠物档案：PetService CRUD + 关联用户 + 疫苗接种历史(JSON) + 过敏史 | 用户端 Web：宠物列表 + 新增/编辑（四态）+ 健康档案(疫苗/过敏史) | 宠物 CRUD 联调 |
| **D4** | 商品模块：CategoryService(树形) + ProductService(CRUD+品牌字段) + SKU 管理 | 管理后台：分类管理（树形表格）+ 商品列表（搜索+分页+上下架按钮） | 分类联调 |
| **D5** | 活体模块：LivePetService + 活体一宠一码(芯片号/血统证书/疫苗记录/品相视频) + 图片上传 MinIO 封装 + 预签名 URL 接口 | 管理后台：商品新增/编辑弹窗（520px + 表单校验 + 图片上传）+ 活体详情页(芯片号/血统证书/视频展示) | 商品完整联调 |
| **D6** | 商品搜索（MySQL 全文索引）+ 用户端商品列表接口 + RBAC 表设计 | 管理后台：活体管理页面 | 搜索接口测试 |
| **D7** | 全局异常处理优化 + @RateLimit 实现 + 操作日志切面 | 用户端 Web：个人中心 + 地址管理 | 自测 |
| **D8** | 接口文档补全 + 代码评审 | 前端走查：CSS var()、图片懒加载、四态 | 评审 |
| **D9** | **Buffer 日**：处理 Phase 1 遗留问题 | 配合联调 | Bug 修复 |
| **D10** | **验收日**：Phase 1 全部功能回归 + 补单元测试 | 配合验收 | Phase 1 评审会 |

**验收标准**：可注册登录、管理宠物信息、后台可上架商品/活体、图片上传 MinIO 正常。

### Phase 2：商品浏览 + 购物车 + 订单流程 + 支付（10 天）

| 天 | 后端 | 前端 | 联调/其他 |
|----|------|------|-----------|
| **D11** | **接口设计日**：订单/购物车/支付契约冻结 + 建表（orders, order_items, cart_items, pay_orders, delivery_templates） | 前端静态页面：首页、详情页、购物车页 | 前后端接口评审 |
| **D12** | 商品浏览/搜索/详情（用户端）+ 组合筛选(分类+品牌+价格区间) + 活体详情(芯片号/血统证书/视频) + MySQL 全文索引 | 用户端 Web：首页(van-list+轮播) + 搜索页(筛选条件) + 商品详情 + 活体详情(一宠一码展示) | 商品浏览联调 |
| **D13** | 购物车：CartService CRUD + 金额计算(BigDecimal) + 转订单预计算 | 用户端 Web：购物车页（编辑+删除+结算） | 购物车联调 |
| **D14** | 订单模块：OrderService 创建订单（状态机 + 金额校验 + 库存预占 + 雪花ID） | 用户端 Web：订单确认页（地址+商品+金额） | 订单创建联调 |
| **D15** | 支付模块：MockPayGateway + 支付接口 + 回调 + RabbitMQ 延时队列(30min未支付自动取消) + 库存回滚 | 用户端 Web：模拟支付页（倒计时+支付按钮） + 订单列表(Tab切换) | 支付链路联调 |
| **D16** | 订单列表/详情/取消 + 运费模板 + 配送时间选择接口(查询可选时间段) | 用户端 Web：订单详情（状态时间轴+取消/支付按钮）+ 配送时间选择器 | 订单全流程自测 |
| **D17** | 库存扣减正式实现（Redis 预扣 + DB 扣减 + 事务回滚） | 用户端 Web：商品详情 SKU 选择交互 | 库存并发测试 |
| **D18** | 退款申请表 + 退款状态（为 Phase 5 铺垫） | 管理后台：订单管理页（列表+详情+状态筛选+发货按钮） | 管理后台订单联调 |
| **D19** | **Buffer 日**：处理 Phase 2 遗留问题 | 配合联调 + 四态检查 | Bug 修复 |
| **D20** | **验收日**：10 单零售完整流程 + 压测下单接口(RT<500ms) + 代码评审 | 前端走查：keepAlive、懒加载、安全区 | Phase 2 评审会 |

**验收标准**：用户可完整下单支付、订单状态流转正常、超时自动取消、库存并发正确。

### Phase 3：服务预约引擎 + 员工工作台 + 到店核销（10 天）

⚠️ **技术难度最高的 Phase，排班引擎和并发预约是核心难点。**

| 天 | 后端 | 前端 | 联调/其他 |
|----|------|------|-----------|
| **D21** | **接口设计日**：排班/预约/核销/员工看板契约 + 建表(stores, employees, schedules, service_bookings) + 排班模型设计 | 员工端 Web 初始化 + Layout + 登录页 | 排班算法评审 |
| **D22** | 门店/员工模块：StoreService + EmployeeService CRUD(含资质/工作状态) + 排班模板(ScheduleTemplate) | 管理后台：门店管理 + 员工管理(资质维护) + 排班模板配置 | 门店员工联调 |
| **D23** | 排班引擎核心：模板生成时段实例 + Redis 预初始化时段库存 + 员工请假锁时段 | 用户端 Web：服务列表页 + 服务详情页 | 排班生成测试 |
| **D24** | 预约模块：BookingService（Redis Lua 扣减 + DB 唯一索引 uk_store_date_time 兜底 + 完整回滚链路） | 用户端 Web：选门店→选日期→选时段（显示库存） | 预约创建联调 |
| **D25** | 员工端接口：任务看板(按员工+日期查预约) + 核销接口(二维码/数字码) + 状态流转 + 员工订单管理(查看/更新状态) | 员工端 Web：任务看板(表格) + 核销弹窗 + 订单管理页 | 核销联调 |
| **D26** | 服务执行：服务中状态更新 + 完工照上传(MinIO预签名) + 完工触发评价事件 | 员工端 Web：服务执行页(上传完工照+状态按钮) | 服务流联调 |
| **D27** | 事件落地：@TransactionalEventListener(AFTER_COMMIT) + 通知用户 + 统计员工工作量 | 用户端 Web：预约列表 + 预约详情(含核销码) | 事件监听测试 |
| **D28** | 预约取消/改期 + 员工请假锁时段 | 用户端 Web：取消按钮 + 改期入口 | 取消/改期联调 |
| **D29** | **Buffer 日** + 并发压测：50 人同时抢同一时段 | 配合联调 + 响应式适配(1366px 菜单折叠) | 防超卖验证 |
| **D30** | **验收日**：服务全流程 5 轮 + 排班跨天/请假/满时段边界测试 + 代码评审 | 前端走查 | Phase 3 评审会 |

**验收标准**：可预约、员工可核销并开始服务、完工后触发评价流程、并发预约无超卖。

### Phase 4：寄养管理 + 每日日志 + 退房结算（10 天）

| 天 | 后端 | 前端 | 联调/其他 |
|----|------|------|-----------|
| **D31** | **接口设计日** + 建表(foster_records, foster_logs) + 费用规则(日租金+超时费×1.5) | 用户端 Web：寄养入口页 + 门店选择页 | 费用计算规则确认 |
| **D32** | FosterService：预约入住(关联宠物+计算预计费用) + 房间/笼位库存 | 用户端 Web：寄养预约页(日期+宠物+费用预估) | 预约入住联调 |
| **D33** | 每日日志：FosterLog CRUD(含饮食量/排便/精神状态/视频) + 图片批量上传 + 日志时间轴查询 | 员工端 Web：寄养列表 + 日志录入页(表单+多图+视频+状态选项) | 日志联调 |
| **D34** | 退房结算：实际费用(日租×天数+超时费×1.5) + 费用明细 VO + 结算接口 | 用户端 Web：寄养详情页(时间轴展示日志) | 费用边界测试(刚好不超时/超时1分钟/跨天) |
| **D35** | 寄养状态机 + 关联订单 + 事件发布 | 员工端 Web：退房结算弹窗(明细+确认) | 退房联调 |
| **D36** | 用户端寄养列表/详情 + 管理后台寄养查询 | 用户端 Web：我的寄养列表 + 详情(日志时间轴+照片) | 用户端展示联调 |
| **D37** | 寄养报表(入住率/营收/门店对比) + 通知模块补齐 | 管理后台：寄养记录查询 + 营收卡片 | 管理后台联调 |
| **D38** | 通知推送：寄养日志更新 → WebSocket 推用户 | 前端：消息中心页 | 通知测试 |
| **D39** | **Buffer 日** | 配合联调 | Bug 修复 |
| **D40** | **验收日**：寄养 3 轮 + 财务 100% 准确 + 代码评审 | 前端走查 | Phase 4 评审会 |

**验收标准**：寄养全流程跑通、日志上传与费用结算准确、超时费计算正确。

### Phase 5：评价系统 + 优惠券 + 售后退款（5 天）

| 天 | 后端 | 前端 | 联调/其他 |
|----|------|------|-----------|
| **D41** | 评价模块：ReviewService(关联订单+图片上传+评分计算) + 评价审核 | 用户端 Web：评价提交页(星级+文字+图片) + 评价列表 | 评价联调 |
| **D42** | 优惠券：Coupon 表 + 领券 + 用券校验(满减/折扣) + 叠加规则引擎 + 过期清理(RabbitMQ 延时) | 用户端 Web：领券中心 + 下单页选券 + 我的优惠券 | 优惠券联调 |
| **D43** | 售后退款：退款申请 → 后台审核 → 状态回滚 + 库存回滚 | 用户端 Web：退款申请页 + 退款进度 | 退款联调 |
| **D44** | 管理后台：优惠券创建/发放 + 退款审核 | 管理后台：优惠券管理页 + 退款审核页 | 管理后台联调 |
| **D45** | **验收日**：评价+优惠券+退款全流程 + 边界(部分退款/超期/已评退款) | 配合验收 | Phase 5 评审会 |

**验收标准**：用户可评价、优惠券可领取抵扣（含叠加规则）、退款流程正常。

### Phase 6：运营大屏 + 报表导出 + 权限细化（5 天）

| 天 | 后端 | 前端 | 联调/其他 |
|----|------|------|-----------|
| **D46** | 运营大屏：DashboardService(独立读模型，聚合各模块 Service，不直接查业务表) | 管理后台：运营大屏(ECharts+数据卡片+CHART_COLORS+30s刷新) | 大屏数据校验 |
| **D47** | 报表导出：EasyExcel + 订单/营收/预约/员工业绩报表 | 管理后台：报表中心(条件筛选+导出按钮) | 导出性能测试(万级数据) |
| **D48** | RBAC 落地：@RequirePermission 注解 + 数据权限(员工只看本门店) + 接口鉴权切面 | 管理后台：角色管理 + 权限分配树 + 菜单动态渲染 | 权限联调(多角色登录) |
| **D49** | 员工端权限 + 操作日志完善 | 员工端 Web：按权限显示菜单 + 数据过滤 | 越权测试 |
| **D50** | **验收日**：大屏实时刷新 + 报表 Excel + 权限边界(越权拦截) | 配合验收 | Phase 6 评审会 |

**验收标准**：大屏数据实时刷新、报表可导出 Excel、不同角色看到不同菜单和数据。

### Phase 7：联调 + 测试 + 部署上线（10 天）

| 天 | 后端 | 前端 | 联调/其他 |
|----|------|------|-----------|
| **D51** | 全链路联调：零售线 + 服务线 + 寄养线各走 2 遍 | 配合冒烟测试 | Bug 集中修复 |
| **D52** | Redis 缓存热点商品数据 + SQL 索引优化 | 配合 | 性能优化 |
| **D53** | 手动测试核心流程：下单、预约、寄养、退款 | 配合 | 功能回归 |
| **D54** | 基础安全检查：SQL注入/XSS/越权/脱敏 | 配合 | 安全修复 |
| **D55** | 修复安全问题 | 配合 | 安全回归 |
| **D56** | 本地 Docker Compose 部署 + Nginx 配置 | 配合 | 本地环境验证 |
| **D57** | 全链路冒烟测试(核心链路走通) | 配合 | Bug 修复 |
| **D58** | **Buffer 日**：遗留问题处理 | 配合 | 紧急修复 |
| **D59** | 回归测试：所有 Phase 验收标准重新验证 | 配合 | Bug 修复 |
| **D60** | **项目总结 + 交付文档** | 配合 | 项目交付 |

**验收标准**：核心链路（零售下单→支付→收货、服务预约→核销→完工、寄养入住→日志→退房）全部跑通，无阻塞性 Bug。

---

## 每次写代码前自检（必须全部通过）

### 后端
- [ ] Controller 里有没有业务逻辑？只准有参数校验 + 调 Service
- [ ] 这个 ServiceImpl 注入了几个依赖？超过 5 个（或 3 个 Mapper）就该拆
- [ ] 有没有直接注入别的模块的 Mapper？必须通过 Service 接口
- [ ] A Service 和 B Service 有没有循环引用？
- [ ] 跨模块写操作用的是 `@TransactionalEventListener(AFTER_COMMIT)` 而不是 `@EventListener`？
- [ ] Redis 扣减后有完整的 try-catch 回滚链路吗？
- [ ] 写操作加 `@Transactional` 了吗？
- [ ] Redis 操作是原子（Lua 脚本）的吗？不是 decrement + if < 0？
- [ ] 金额用 `BigDecimal` 了吗？状态机校验了吗？
- [ ] 异常是抛 `BizException` 还是吞掉了？
- [ ] 所有核心表有 `is_deleted` 字段吗？查询加了 `is_deleted = 0` 吗？
- [ ] 接口路径有 `/api/v1/` 前缀吗？

### 前端
- [ ] CSS 中颜色/间距/字号用的是 `var(--xxx)` 还是裸值？
- [ ] 列表组件：有 loading/empty/error/success 四种状态吗？
- [ ] 图片用了 `el-image` + `lazy` 吗？有宽高占位吗？
- [ ] API 调用走 `@/api/` 封装函数还是直接写 axios？
- [ ] 路由配置了懒加载吗？列表页加了 keepAlive 吗？
- [ ] 危险按钮有 `ElMessageBox.confirm()` 二次确认吗？
- [ ] 文件上传用的是预签名 URL 直传 MinIO，而不是走后端转发吗？

### 安全
- [ ] 日志中是否打印了密码/Token/手机号？手机号必须脱敏为 `138****1234`
- [ ] SQL 语句有没有字符串拼接？必须全部参数化
- [ ] 文件上传接口有服务端 MIME 校验吗？不仅信赖前端 accept
- [ ] 敏感接口（登录/领券/下单）有 @RateLimit 防刷吗？
