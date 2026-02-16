-- KEYS[1] - Rate limiter key (ZSET)
-- ARGV[1] - window_ms (window duration in milliseconds)
-- ARGV[2] - capacity (max requests in window)
-- ARGV[3] - now (current timestamp in milliseconds)
-- ARGV[4] - member (unique value for this request, e.g., timestamp-UUID)
-- ARGV[5] - weight (number of tokens/requests to add)

local key = KEYS[1]
local window_ms = tonumber(ARGV[1])
local capacity = tonumber(ARGV[2])
local now = tonumber(ARGV[3])
local member = ARGV[4]
local weight = tonumber(ARGV[5])

local window_start = now - window_ms

-- Remove timestamps older than the window
redis.call('ZREMRANGEBYSCORE', key, 0, window_start)

-- Get current count in the window
local current_count = redis.call('ZCARD', key)

local allowed = 0
if current_count + weight <= capacity then
    -- Add the new request(s) to the set
    -- If weight > 1, we add multiple members with slightly different IDs
    for i = 1, weight do
        redis.call('ZADD', key, now, member .. ":" .. i)
    end
    -- Set/refresh expiration for the entire set
    redis.call('PEXPIRE', key, window_ms)
    allowed = 1
end

return allowed
