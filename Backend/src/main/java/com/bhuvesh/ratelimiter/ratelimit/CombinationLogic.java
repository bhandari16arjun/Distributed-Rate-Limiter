package com.bhuvesh.ratelimiter.ratelimit;

public enum CombinationLogic {
    ALL_MUST_PASS,
    ANY_CAN_PASS,
    WEIGHTED_AVERAGE,
    HIERARCHICAL_AND,
    PRIORITY_BASED
}
