package com.jimedrand.rarecreeper.policy;

import java.util.concurrent.atomic.AtomicLong;

public final class ModStats {
    private final AtomicLong creeperChecksAllowed = new AtomicLong();
    private final AtomicLong creeperChecksDenied = new AtomicLong();
    private final AtomicLong creeperExplosionsProtected = new AtomicLong();
    private final AtomicLong hostileCyclesSkipped = new AtomicLong();

    public void recordCreeperAllowed() {
        creeperChecksAllowed.incrementAndGet();
    }

    public void recordCreeperDenied() {
        creeperChecksDenied.incrementAndGet();
    }

    public void recordExplosionProtected() {
        creeperExplosionsProtected.incrementAndGet();
    }

    public void recordHostileCycleSkipped() {
        hostileCyclesSkipped.incrementAndGet();
    }

    public long getCreeperChecksAllowed() {
        return creeperChecksAllowed.get();
    }

    public long getCreeperChecksDenied() {
        return creeperChecksDenied.get();
    }

    public long getCreeperExplosionsProtected() {
        return creeperExplosionsProtected.get();
    }

    public long getHostileCyclesSkipped() {
        return hostileCyclesSkipped.get();
    }
}
