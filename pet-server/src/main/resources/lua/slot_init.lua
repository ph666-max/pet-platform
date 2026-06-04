-- 时段库存初始化（仅当 key 不存在时设置）
-- KEYS[1] = booking:slot:{storeId}:{date}:{time}
-- ARGV[1] = maxCapacity
if redis.call('EXISTS', KEYS[1]) == 0 then
    redis.call('SET', KEYS[1], ARGV[1])
    return 1
end
return 0
