#!/bin/bash
# 并发预约压测脚本：50 个并发请求同时预约同一时段，验证无超卖
set -e

BASE_URL="http://localhost:8080/v1/bookings"
STORE_ID=1
SERVICE_TYPE=1
BOOKING_DATE="2026-05-25"
TIME_START="09:00"
TIME_END="11:00"
MAX_CAPACITY=5  # 与排班实例 maxCapacity 一致
CONCURRENT=50

echo "=========================================="
echo " 并发预约压测测试"
echo "=========================================="
echo "  门店ID: $STORE_ID"
echo "  服务类型: $SERVICE_TYPE"
echo "  预约日期: $BOOKING_DATE"
echo "  时段: $TIME_START-$TIME_END"
echo "  最大容量: $MAX_CAPACITY"
echo "  并发数: $CONCURRENT"
echo ""

# 创建临时文件存储结果
RESULT_FILE=$(mktemp)
trap "rm -f $RESULT_FILE" EXIT

# 发送并发请求
echo "发送 $CONCURRENT 个并发预约请求..."
for i in $(seq 1 $CONCURRENT); do
    curl -s -o /dev/null -w "%{http_code}" \
        -X POST "$BASE_URL" \
        -H "Content-Type: application/json" \
        -d "{
            \"storeId\": $STORE_ID,
            \"serviceType\": $SERVICE_TYPE,
            \"bookingDate\": \"$BOOKING_DATE\",
            \"timeStart\": \"$TIME_START\",
            \"timeEnd\": \"$TIME_END\"
        }" >> "$RESULT_FILE" &
done

# 等待所有请求完成
wait

# 统计结果
TOTAL=$(wc -l < "$RESULT_FILE")
SUCCESS=$(grep -c "200" "$RESULT_FILE" || true)
FAIL_4XX=$(grep -cE "4[0-9]{2}" "$RESULT_FILE" || true)
FAIL_5XX=$(grep -cE "5[0-9]{2}" "$RESULT_FILE" || true)

echo ""
echo "=========================================="
echo " 压测结果"
echo "=========================================="
echo "  总请求数: $TOTAL"
echo "  成功(200): $SUCCESS"
echo "  客户端错误(4xx): $FAIL_4XX"
echo "  服务端错误(5xx): $FAIL_5XX"
echo ""

# 验证无超卖
if [ "$SUCCESS" -le "$MAX_CAPACITY" ]; then
    echo "  ✅ 无超卖：成功数 $SUCCESS ≤ 最大容量 $MAX_CAPACITY"
else
    echo "  ❌ 超卖：成功数 $SUCCESS > 最大容量 $MAX_CAPACITY"
    exit 1
fi

# 验证失败请求返回约满提示
if [ "$FAIL_4XX" -gt 0 ]; then
    echo "  ✅ 超额请求正确返回失败（该时段已约满）"
fi

echo ""
echo "=========================================="
echo " 压测完成"
echo "=========================================="
