package com.example.backend_core.service;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

import org.springframework.stereotype.Component;

/**
 * Lightweight thread-safe Circuit Breaker protecting the self-hosted Render AI node.
 */
@Component
public class CloudAiCircuitBreaker {

    public enum State {
        CLOSED,
        OPEN,
        HALF_OPEN
    }

    private static final int FAILURE_THRESHOLD = 2;
    private static final long COOLDOWN_MS = 60_000L;

    private final AtomicReference<State> state = new AtomicReference<>(State.CLOSED);
    private final AtomicInteger consecutiveFailures = new AtomicInteger(0);
    private final AtomicLong openedAtMs = new AtomicLong(0L);
    private final long cooldownMs;

    public CloudAiCircuitBreaker() {
        this(COOLDOWN_MS);
    }

    public CloudAiCircuitBreaker(long cooldownMs) {
        this.cooldownMs = cooldownMs;
    }

    public boolean allowPrimaryRequest() {
        return allowPrimaryRequest(System.currentTimeMillis());
    }

    public boolean allowPrimaryRequest(long nowMs) {
        State current = state.get();
        if (current == State.CLOSED) {
            return true;
        }
        if (current == State.OPEN) {
            if (nowMs - openedAtMs.get() >= cooldownMs) {
                state.compareAndSet(State.OPEN, State.HALF_OPEN);
                return true;
            }
            return false;
        }
        // HALF_OPEN allows probe request
        return true;
    }

    public void recordSuccess() {
        consecutiveFailures.set(0);
        state.set(State.CLOSED);
    }

    public void recordFailure() {
        recordFailure(System.currentTimeMillis());
    }

    public void recordFailure(long nowMs) {
        int failures = consecutiveFailures.incrementAndGet();
        if (state.get() == State.HALF_OPEN || failures >= FAILURE_THRESHOLD) {
            openedAtMs.set(nowMs);
            state.set(State.OPEN);
        }
    }

    public State getState() {
        return state.get();
    }

    public int getConsecutiveFailures() {
        return consecutiveFailures.get();
    }
}
