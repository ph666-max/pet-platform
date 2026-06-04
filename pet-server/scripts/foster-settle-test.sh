#!/bin/bash
# 寄养并发结算压测脚本
# 10 个并发请求同时结算同一寄养记录，验证幂等拒绝
set -e

BASE_URL="http://localhost:8080/v1/foster"
RECORD_ID=${1:-1}

echo "=========================================="
echo " 寄养并发结算压测"
echo " 记录ID: $RECORD_ID"
echo " 并发数: 10"
echo "=========================================="

# 创建临时目录存放响应
TMP_DIR=$(mktemp -d)
trap "rm -rf $TMP_DIR" EXIT

echo ""
echo "发送 10 个并发结算请求..."

# 并发发送 10 个结算请求
for i in $(seq 1 10); do
    curl -s -X POST "${BASE_URL}/${RECORD_ID}/settle" \
        -H "Content-Type: application/json" \
        -o "${TMP_DIR}/response_${i}.json" \
        -w "%{http_code}" \
        >> "${TMP_DIR}/codes.txt" &
done

# 等待所有请求完成
wait

echo ""
echo "结果分析:"
echo "------------------------------------------"

# 统计成功和失败数
SUCCESS_COUNT=0
FAIL_COUNT=0

for i in $(seq 1 10); do
    CODE=$(sed -n "${i}p" "${TMP_DIR}/codes.txt")
    BODY=$(cat "${TMP_DIR}/response_${i}.json" 2>/dev/null || echo "{}")
    echo "  请求 $i: HTTP $CODE"

    if [ "$CODE" = "200" ]; then
        SUCCESS_COUNT=$((SUCCESS_COUNT + 1))
    else
        FAIL_COUNT=$((FAIL_COUNT + 1))
    fi
done

echo "------------------------------------------"
echo "  成功: $SUCCESS_COUNT"
echo "  失败: $FAIL_COUNT"

echo ""
if [ "$SUCCESS_COUNT" -eq 1 ] && [ "$FAIL_COUNT" -eq 9 ]; then
    echo "  ✅ 幂等验证通过：仅 1 次成功，9 次被拒绝"
elif [ "$SUCCESS_COUNT" -eq 0 ]; then
    echo "  ⚠️  所有请求均失败（记录可能状态不对或不存在）"
else
    echo "  ❌ 幂等验证失败：成功 $SUCCESS_COUNT 次（期望 1 次）"
fi

echo ""
echo "=========================================="
echo " 压测完成"
echo "=========================================="
