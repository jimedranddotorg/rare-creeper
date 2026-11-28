package com.jimedrand.rarecreeper.policy;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class CreeperTracker {
    private static final long DEFAULT_RESYNC_INTERVAL_TICKS = 100L;

    private final Map<String, Integer> counts = new ConcurrentHashMap<>();
    private final Map<String, Long> lastSyncTick = new ConcurrentHashMap<>();

    public void onCreeperAdded(String dimensionId) {
        counts.merge(dimensionId, 1, Integer::sum);
    }

    public void onCreeperRemoved(String dimensionId) {
        counts.compute(dimensionId, (k, existing) -> {
            if (existing == null || existing <= 1) {
                return 0;
            }
            return existing - 1;
        });
    }

    public int getCount(String dimensionId) {
        return counts.getOrDefault(dimensionId, 0);
    }

    public boolean needsResync(String dimensionId, long gameTime) {
        Long last = lastSyncTick.get(dimensionId);
        return last == null || (gameTime - last) >= DEFAULT_RESYNC_INTERVAL_TICKS || gameTime < last;
    }

    public void syncCount(String dimensionId, int actualCount, long gameTime) {
        counts.put(dimensionId, Math.max(0, actualCount));
        lastSyncTick.put(dimensionId, gameTime);
    }

    public void clearDimension(String dimensionId) {
        counts.remove(dimensionId);
        lastSyncTick.remove(dimensionId);
    }
}
