package com.jimedrand.rarecreeper.policy;

import com.jimedrand.rarecreeper.config.RareCreeperConfig;

public final class ExplosionPolicy {
    private final RareCreeperConfig config;

    public ExplosionPolicy(RareCreeperConfig config) {
        this.config = config;
    }

    public boolean shouldPreventBlockDestruction() {
        return config.preventBlockDestruction();
    }

    public boolean shouldReduceParticles() {
        return config.reduceExplosionParticles();
    }

    public float scaleRadius(float baseRadius) {
        return (float) Math.max(0.0, baseRadius * config.explosionDamageMultiplier());
    }
}
