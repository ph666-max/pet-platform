-- 时段库存原子扣减
-- KEYS[1] = booking:slot:{storeId}:{date}:{time}
-- ARGV[1] = 1 (扣减数量)
local current = tonumber(redis.call('GET', KEYS[1]))
if current == nil then
    return -1
end
if current < tonumber(ARGV[1]) then
    return -1
end
redis.call('DECRBY', KEYS[1], ARGV[1])
return current - tonumber(ARGV[1])
