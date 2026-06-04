-- 库存回滚 Lua 脚本
-- KEYS[1]: stock:{skuId}
-- ARGV[1]: 回滚数量
-- 返回: 回滚后的库存值

return redis.call('INCRBY', KEYS[1], ARGV[1])
