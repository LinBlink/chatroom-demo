
-- key: redis的key | argv: 传入的key对应的value

--    如果key中的uuid和传入的uuid相等，删除uuid
if redis.call('get',KEYS[1]) == ARGV[1] then
    return redis.call('del', KEYS[1])
else
    -- 失败返回0
    return 0
end

-- 注意返回的是整数