package com.edutech.auth.domain.policy;

public class AccountLockPolicy {

    private final int maxAttempts;
    private final long windowSeconds;

    public AccountLockPolicy(int maxAttempts, long windowSeconds) {
        this.maxAttempts = maxAttempts;
        this.windowSeconds = windowSeconds;
    }

    public boolean shouldLock(int failedAttempts) {
        return failedAttempts >= maxAttempts;
    }

    public int getMaxAttempts() {
        return maxAttempts;
    }

    public long getWindowSeconds() {
        return windowSeconds;
    }
}
