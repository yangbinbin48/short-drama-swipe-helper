package local.hongguo.adhelper;

public final class CountdownDetector {
    /** Landscape pages may expose only the ad badge with no readable countdown or end prompt. */
    private static final long BLIND_DELAY_MS = 1500;
    private static final long BLIND_RETRY_MS = 4000;
    private int lastSeconds = -1;
    private boolean sawPositive;
    private boolean sawDecrease;
    private boolean fired;
    private long lastAdAt = -1;
    private long lastPositiveAt;
    private long zeroAt = -1;
    private long directAt = -1;
    private long blindSince = -1;
    private long lastBlindAt = -1;
    /** How long the ready prompt must stay visible before swiping. User-tunable. */
    private long readyDelayMs = 600;

    /** Clamp to 0-5000 ms so a bad stored value cannot stall or spam swipes. */
    public void readyDelayMs(long value) {
        readyDelayMs = Math.max(0, Math.min(5000, value));
    }

    public boolean observe(boolean adVisible, Integer seconds, boolean ready, long now) {
        if (!adVisible) {
            directAt = -1;
            if (lastAdAt >= 0 && now - lastAdAt >= 1500) reset();
            return false;
        }
        lastAdAt = now;
        if (fired) return false;
        if (ready && seconds == null) {
            if (directAt < 0) directAt = now;
            if (now - directAt >= readyDelayMs) return fire();
        } else directAt = -1;
        if (seconds != null) {
            if (seconds < 0 || seconds > 120) return false;
            if (lastSeconds >= 0 && seconds > lastSeconds + 1) {
                sawPositive = false;
                sawDecrease = false;
                zeroAt = -1;
            }
            if (seconds > 0) {
                sawPositive = true;
                lastPositiveAt = now;
                zeroAt = -1;
            }
            if (lastSeconds > seconds) sawDecrease = true;
            lastSeconds = seconds;
            if (seconds == 0 && sawPositive && sawDecrease) {
                if (zeroAt < 0) zeroAt = now;
                if (now - zeroAt >= 500) return fire();
            }
        } else if (ready && sawPositive && sawDecrease && lastSeconds <= 1
                && now - lastPositiveAt >= 1500 && now - lastPositiveAt <= 4000) {
            return fire();
        }
        return false;
    }

    private boolean fire() {
        fired = true;
        return true;
    }

    /** Fallback for pages where only the ad badge is exposed (e.g. landscape player):
        the badge must stay stable, then swipe once and retry at a fixed interval
        until the badge disappears or a readable prompt shows up. */
    public boolean observeBlind(boolean adVisible, Integer seconds, boolean ready, long now) {
        if (!adVisible || seconds != null || ready) {
            blindSince = -1;
            return false;
        }
        if (blindSince < 0) blindSince = now;
        if (now - blindSince < BLIND_DELAY_MS) return false;
        if (lastBlindAt >= 0 && now - lastBlindAt < BLIND_RETRY_MS) return false;
        lastBlindAt = now;
        return true;
    }

    public void reset() {
        lastSeconds = -1;
        sawPositive = false;
        sawDecrease = false;
        fired = false;
        lastAdAt = -1;
        zeroAt = -1;
        directAt = -1;
        blindSince = -1;
        lastBlindAt = -1;
    }
}
