-- KEYS[1] - Rate limiter key
-- ARGV[1] - capacity (max requests per window)
-- ARGV[2] - window_ms (window duration in milliseconds)
-- ARGV[3] - requested (tokens requested)
-- ARGV[4] - window_start (start timestamp of current window)

local key = KEYS[1]
local capacity = tonumber(ARGV[1])
local window_ms = tonumber(ARGV[2])
local requested = tonumber(ARGV[3])
local window_start = tonumber(ARGV[4])

-- Get current window count
local current_count = tonumber(redis.call('GET', key) or "0")

local allowed = 0
if current_count + requested <= capacity then
    -- If within capacity, increment the count
    redis.call('INCRBY', key, requested)
    -- Set/refresh expiration to expire at the end of the window
    redis.call('PEXPIRE', key, window_ms)
    allowed = 1
    current_count = current_count + requested
end

local remaining_tokens = capacity - current_count
return {allowed, remaining_tokens, capacity}
