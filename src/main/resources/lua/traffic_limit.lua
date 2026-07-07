-- KEYS[1] key
-- ARGV[1] 1秒内拦截的请求阈值
-- ARGV[2] TTL时间

local current = redis.call("INCR", KEYS[1])
if current == 1 then
    -- TTL - 2s
    redis.call("EXPIRE", KEYS[1], ARGV[2])
end

-- 1s中大于10次请求，拦截
if current > tonumber(ARGV[1]) then
    return 0
--    拦截返回0
end

-- 正常返回1
return 1