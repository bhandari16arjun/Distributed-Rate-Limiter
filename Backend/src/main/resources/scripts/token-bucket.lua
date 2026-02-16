-- KEYS[1] - Rate limiter key
-- ARGV[1] - capacity
-- ARGV[2] - refill_rate
-- ARGV[3] - requested (if 0, this is a read-only check)
-- ARGV[4] - now

local key = KEYS[1]
local capacity = tonumber(ARGV[1])
local refill_rate = tonumber(ARGV[2])
local requested = tonumber(ARGV[3])
local now = tonumber(ARGV[4])

local data = redis.call('HMGET', key, 'tokens', 'last_refill_time')
local current_tokens = tonumber(data[1])
local last_refill_time = tonumber(data[2])

if current_tokens == nil then
    current_tokens = capacity
    last_refill_time = now
end

local time_passed = now - last_refill_time
local tokens_to_add = math.floor(time_passed / 1000 * refill_rate)
current_tokens = math.min(capacity, current_tokens + tokens_to_add)

-- Check if this is just a READ-ONLY request
if requested == 0 then
    return {1, current_tokens, capacity}
end

local allowed = 0
if current_tokens >= requested then
    current_tokens = current_tokens - requested
    allowed = 1
    -- Only update database if we actually consumed or refilled
    redis.call('HSET', key, 'tokens', current_tokens, 'last_refill_time', now)
    redis.call('EXPIRE', key, 3600)
end

return {allowed, current_tokens, capacity}