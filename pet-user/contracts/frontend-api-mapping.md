# 用户端 Web — 接口契约映射

> 来源：`pet-server/contracts/api-v1-core.yaml` + 各模块 Controller 注解
> 冻结日期：2026-05-26
> 适用范围：`pet-user` 所有 `api/*.js` 模块

---

## 统一响应格式

```json
{
  "code": 200,
  "msg": "success",
  "data": {},
  "timestamp": 1716700800000
}
```

**关键规则**：
- `code === 200` 才算成功，HTTP status 不可作为判断依据
- 调用方（`api/*.js`）接收的是 `data` 字段内容，由 `request.js` 拦截器解包
- 分页响应：`data: { records: [], total: 100, page: 1, size: 20 }`

---

## 一、认证模块

| 方法 | 路径 | 说明 | Auth | 请求体 | 响应 data |
|------|------|------|------|--------|-----------|
| POST | `/api/v1/auth/register` | 用户注册 | 无 | `{ phone, password, nickname? }` | `{ userId, token, nickname, phone }` |
| POST | `/api/v1/auth/login` | 用户登录 | 无 | `{ phone, password }` | `{ userId, token, nickname, phone, avatar? }` |

---

## 二、用户模块

| 方法 | 路径 | 说明 | Auth | 请求体 | 响应 data |
|------|------|------|------|--------|-----------|
| GET | `/api/v1/users/me` | 获取当前用户信息 | Bearer | — | `{ id, phone, nickname, avatar?, createdAt }` |
| PUT | `/api/v1/users/me` | 更新个人信息 | Bearer | `{ nickname?, avatar? }` | 更新后的 User 对象 |

---

## 三、地址模块

| 方法 | 路径 | 说明 | Auth | 请求体 | 响应 data |
|------|------|------|------|--------|-----------|
| GET | `/api/v1/addresses` | 地址列表 | Bearer | — | `[{ id, name, phone, province, city, district, detail, isDefault }]` |
| POST | `/api/v1/addresses` | 新增地址 | Bearer | `{ name, phone, province, city, district, detail, isDefault }` | 新地址对象 |
| PUT | `/api/v1/addresses/{id}` | 更新地址 | Bearer | `{ name?, phone?, province?, city?, district?, detail?, isDefault? }` | 更新后的地址 |
| DELETE | `/api/v1/addresses/{id}` | 删除地址 | Bearer | — | — |
| PUT | `/api/v1/addresses/{id}/default` | 设为默认地址 | Bearer | — | — |

---

## 四、宠物档案模块

| 方法 | 路径 | 说明 | Auth | 请求体 | 响应 data |
|------|------|------|------|--------|-----------|
| GET | `/api/v1/pets` | 我的宠物列表 | Bearer | — | `[{ id, userId, name, avatar?, species, breed, age, gender, vaccineHistory, allergies }]` |
| GET | `/api/v1/pets/{id}` | 宠物详情 | Bearer | — | 单条 Pet 对象 |
| POST | `/api/v1/pets` | 添加宠物 | Bearer | `{ name, species, breed, age, gender, allergies? }` | 新宠物对象 |
| PUT | `/api/v1/pets/{id}` | 编辑宠物 | Bearer | `{ name?, species?, breed?, age?, gender?, allergies? }` | 更新后的宠物 |
| DELETE | `/api/v1/pets/{id}` | 删除宠物 | Bearer | — | — |

---

## 五、商品模块

| 方法 | 路径 | 说明 | Auth | Query Params | 响应 data |
|------|------|------|------|-------------|-----------|
| GET | `/api/v1/products` | 商品列表（搜索+筛选+分页） | 无 | `keyword?` `category?`(food/toy/medical/accessory) `brand?` `minPrice?` `maxPrice?` `sort?`(price_asc/price_desc/sales_desc/rating_desc) `page?`(default:1) `size?`(default:20) | `{ records: [Product], total, page, size }` |
| GET | `/api/v1/products/{id}` | 商品详情 | 无 | — | 单条 Product 对象 |

### Product 对象

```json
{
  "id": 1234567890,
  "name": "皇家成犬粮",
  "category": "food",
  "brand": "皇家",
  "price": 298.00,
  "originalPrice": 358.00,
  "images": ["http://minio:9000/..."],
  "description": "...",
  "stock": 156,
  "sales": 2341,
  "rating": 4.8,
  "reviewCount": 523
}
```

---

## 六、活体宠物模块

| 方法 | 路径 | 说明 | Auth | 响应 data |
|------|------|------|------|-----------|
| GET | `/api/v1/live-pets` | 活体列表 | 无 | `{ records: [LivePet], total, page, size }` |
| GET | `/api/v1/live-pets/{id}` | 活体详情 | 无 | 单条 LivePet 对象 |

### LivePet 对象

```json
{
  "id": 1234567890,
  "name": "小奶糖",
  "species": "dog",
  "breed": "金毛寻回犬",
  "age": 3,
  "gender": "female",
  "chipId": "CHIP-2024-GR-001",
  "pedigree": "CKU-2024-123456",
  "vaccineRecords": [
    { "id": "v1", "name": "狂犬疫苗", "date": "2024-01-15", "nextDate": "2025-01-15", "hospital": "宠爱动物医院" }
  ],
  "videoUrl": "http://minio:9000/...",
  "price": 8800.00,
  "images": ["http://minio:9000/..."],
  "description": "...",
  "healthStatus": "健康"
}
```

---

## 七、购物车模块

| 方法 | 路径 | 说明 | Auth | 请求体/Params | 响应 data |
|------|------|------|------|--------------|-----------|
| GET | `/api/v1/cart` | 购物车列表 | Bearer | — | `[{ id, productId, product:{}, quantity }]` |
| POST | `/api/v1/cart` | 添加商品 | Bearer | `{ productId, quantity }` | 更新后的购物车列表 |
| PUT | `/api/v1/cart/{id}` | 更新数量 | Bearer | `{ quantity }` | — |
| DELETE | `/api/v1/cart/{id}` | 删除商品 | Bearer | — | — |
| GET | `/api/v1/cart/checkout` | 结算预计算（验库存+算运费+算优惠） | Bearer | — | `{ items, totalPrice, shippingFee, discountAmount, finalPrice, availableCoupons }` |

---

## 八、订单模块

| 方法 | 路径 | 说明 | Auth | 请求体/Params | 响应 data |
|------|------|------|------|--------------|-----------|
| POST | `/api/v1/orders` | 创建订单 | Bearer | `{ addressId, deliveryDate?, deliveryTimeSlot?, couponId?, note? }` | `{ id, orderNo, status, items, totalAmount, discountAmount, shippingFee, finalAmount, createdAt }` |
| GET | `/api/v1/orders` | 订单列表 | Bearer | `status?` `page?` `size?` | `{ records: [Order], total, page, size }` |
| GET | `/api/v1/orders/{id}` | 订单详情 | Bearer | — | 单条 Order 对象 |
| PUT | `/api/v1/orders/{id}/cancel` | 取消订单 | Bearer | — | 更新后的订单 |

---

## 九、支付模块

| 方法 | 路径 | 说明 | Auth | 请求体 | 响应 data |
|------|------|------|------|--------|-----------|
| POST | `/api/v1/pay/create` | 创建支付单 | Bearer | `{ orderId, payType }` | `{ payNo, orderId, amount, payType, qrCode? }` |
| POST | `/api/v1/pay/{payNo}/mock-pay` | 模拟支付（开发环境） | Bearer | — | `{ payNo, status: "paid" }` |

---

## 十、服务预约模块

| 方法 | 路径 | 说明 | Auth | 请求体/Params | 响应 data |
|------|------|------|------|--------------|-----------|
| POST | `/api/v1/bookings` | 创建预约 | Bearer | `{ petId, serviceType, storeId, bookingDate, timeSlot, note? }` | 预约对象 `{ id, petId, serviceType, bookingDate, timeSlot, status }` |
| GET | `/api/v1/bookings` | 我的预约列表 | Bearer | `status?` `page?` `size?` | `{ records, total, page, size }` |
| GET | `/api/v1/bookings/{id}` | 预约详情 | Bearer | — | 预约对象 |
| GET | `/api/v1/bookings/slots` | 查询可用时段 | Bearer | `storeId` `date` | `[{ slot: "09:00-11:00", available: true }]` |
| PUT | `/api/v1/bookings/{id}/cancel` | 取消预约 | Bearer | — | — |
| PUT | `/api/v1/bookings/{id}/reschedule` | 改期 | Bearer | `{ bookingDate, timeSlot }` | 更新后的预约 |

---

## 十一、寄养模块

| 方法 | 路径 | 说明 | Auth | 请求体 | 响应 data |
|------|------|------|------|--------|-----------|
| POST | `/api/v1/foster/checkin` | 预约入住 | Bearer | `{ petId, storeId, checkinDate, expectedCheckoutDate }` | 寄养记录对象 |
| GET | `/api/v1/foster` | 我的寄养列表 | Bearer | — | `[{ id, petId, pet:{}, storeId, checkinDate, checkoutDate, status, dailyFee }]` |
| GET | `/api/v1/foster/{id}` | 寄养详情（含日志时间轴） | Bearer | — | 寄养记录 + `logs:[]` |
| POST | `/api/v1/foster/{id}/settle` | 退房结算 | Bearer | — | `{ totalDays, dailyFee, overtimeHours, overtimeFee, totalAmount }` |
| PUT | `/api/v1/foster/{id}/cancel` | 取消寄养 | Bearer | — | — |
| GET | `/api/v1/foster/{id}/logs` | 寄养日志列表 | Bearer | — | `[{ id, fosterId, date, foodAmount, stoolStatus, spiritStatus, videoUrl?, images[] }]` |

---

## 十二、优惠券模块

| 方法 | 路径 | 说明 | Auth | 请求体 | 响应 data |
|------|------|------|------|--------|-----------|
| GET | `/api/v1/coupons` | 可领取的优惠券列表 | Bearer | — | `[{ id, code, name, type, value, minAmount, validFrom, validTo }]` |
| GET | `/api/v1/coupons/mine` | 我的优惠券 | Bearer | — | `[{ id, code, name, type, value, minAmount, used, validFrom, validTo }]` |
| POST | `/api/v1/coupons/{id}/claim` | 领取优惠券 | Bearer | — | 领取结果 |

---

## 十三、评价模块

| 方法 | 路径 | 说明 | Auth | 请求体 | 响应 data |
|------|------|------|------|--------|-----------|
| POST | `/api/v1/reviews` | 提交评价 | Bearer | `{ orderId, productId?, serviceId?, rating, content, images?[] }` | 评价对象 |
| GET | `/api/v1/reviews/{id}` | 评价详情 | 无 | — | 评价对象 |
| GET | `/api/v1/reviews/product/{productId}` | 商品评价列表 | 无 | — | `[{ id, userId, userName, userAvatar?, rating, content, images[], createdAt }]` |

---

## 十四、配送模块

| 方法 | 路径 | 说明 | Auth | Query Params | 响应 data |
|------|------|------|------|-------------|-----------|
| GET | `/api/v1/delivery/time-slots` | 可选配送时间段 | Bearer | `date` `storeId?` | `[{ slot: "09:00-11:00", available: true }]` |

---

## 十五、文件上传模块

| 方法 | 路径 | 说明 | Auth | Query Params | 响应 data |
|------|------|------|------|-------------|-----------|
| GET | `/api/v1/files/presigned-url` | 获取 MinIO 预签名上传 URL | Bearer | `filename` `contentType` | `{ uploadUrl, objectKey, accessUrl }` |

> **上传流程**：前端 GET 预签名 URL → PUT 直传 MinIO → 提交表单时传 `objectKey`

---

## 十六、通知模块

| 方法 | 路径 | 说明 | Auth | 响应 data |
|------|------|------|------|-----------|
| GET | `/api/v1/notifications` | 通知列表 | Bearer | `[{ id, title, content, type, isRead, createdAt }]` |
| GET | `/api/v1/notifications/unread-count` | 未读通知数 | Bearer | `{ count: 3 }` |
| PUT | `/api/v1/notifications/{id}/read` | 标记已读 | Bearer | — |

---

## 十七、门店模块

| 方法 | 路径 | 说明 | Auth | 响应 data |
|------|------|------|------|-----------|
| GET | `/api/v1/stores` | 门店列表 | 无 | `[{ id, name, address, phone, businessHours }]` |

---

## 前端 api/ 模块 → 接口映射速查表

| 前端 api 模块 | 调用的接口 |
|---------------|-----------|
| `api/auth.js` | POST /auth/register, POST /auth/login |
| `api/user.js` | GET/PUT /users/me |
| `api/address.js` | CRUD /addresses |
| `api/pet.js` | CRUD /pets |
| `api/product.js` | GET /products, GET /products/{id} |
| `api/livepet.js` | GET /live-pets, GET /live-pets/{id} |
| `api/cart.js` | CRUD /cart, GET /cart/checkout |
| `api/order.js` | POST /orders, GET /orders, GET /orders/{id}, PUT /orders/{id}/cancel |
| `api/payment.js` | POST /pay/create, POST /pay/{payNo}/mock-pay |
| `api/booking.js` | CRUD /bookings, GET /bookings/slots |
| `api/foster.js` | CRUD /foster + /foster/{id}/logs + /foster/{id}/settle |
| `api/coupon.js` | GET /coupons, GET /coupons/mine, POST /coupons/{id}/claim |
| `api/review.js` | POST /reviews, GET /reviews/{id}, GET /reviews/product/{productId} |
| `api/delivery.js` | GET /delivery/time-slots |
| `api/file.js` | GET /files/presigned-url |
| `api/notification.js` | GET /notifications, GET /notifications/unread-count, PUT /notifications/{id}/read |
| `api/store.js` | GET /stores |
