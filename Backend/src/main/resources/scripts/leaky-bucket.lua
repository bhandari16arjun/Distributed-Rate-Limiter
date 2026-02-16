-- KEYS[1] - Rate limiter key
-- ARGV[1] - capacity (max bucket size)
-- ARGV[2] - leak_rate (tokens per second)
-- ARGV[3] - requested (tokens requested)
-- ARGV[4] - now (current timestamp in milliseconds)

local key = KEYS[1]
local capacity = tonumber(ARGV[1])
local leak_rate = tonumber(ARGV[2])
local requested = tonumber(ARGV[3])
local now = tonumber(ARGV[4])

-- Get current bucket level and last leak time
local data = redis.call('HMGET', key, 'level', 'last_leak_time')
local level = tonumber(data[1] or "0")
local last_leak_time = tonumber(data[2])

if last_leak_time == nil then
    last_leak_time = now
end

-- Process requests at leak rate (simulate draining)
local time_passed = now - last_leak_time
local leaked_amount = time_passed / 1000 * leak_rate
level = math.max(0, level - leaked_amount)

local allowed = 0
local estimated_wait = 0

if level + requested <= capacity then
    -- If within capacity, add requested amount to level
    level = level + requested
    allowed = 1
    -- Calculate estimated wait time
    estimated_wait = math.floor(level / leak_rate * 1000) -- Convert to milliseconds
else
    -- Reject if bucket would overflow
    estimated_wait = -1 -- Indicate rejection due to capacity
end

-- Update bucket level and last leak time
redis.call('HSET', key, 'level', level, 'last_leak_time', now)
-- Set expiration for the key
redis.call('EXPIRE', key, 3600)

return {allowed, level, capacity, leak_rate, last_leak_time, estimated_wait}
