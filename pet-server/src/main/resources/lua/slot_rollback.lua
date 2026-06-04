-- 时段库存回滚
-- KEYS[1] = booking:slot:{storeId}:{date}:{time}
-- ARGV[1] = 回滚数量
redis.call('INCRBY', KEYS[1], ARGV[1])
return redis.call('GET', KEYS[1])
