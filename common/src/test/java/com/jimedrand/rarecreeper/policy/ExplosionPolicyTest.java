package com.jimedrand.rarecreeper.policy;

import com.jimedrand.rarecreeper.config.RareCreeperConfig;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ExplosionPolicyTest {

    @Test
    void scaleRadius_appliesConfiguredDamageMultiplier() {
        RareCreeperConfig config = new RareCreeperConfig(
                1, 1, 0.15, 1, false, true, true, true, 0.5, 70, 1, 128, false
        );
        ExplosionPolicy policy = new ExplosionPolicy(config);

        assertTrue(policy.shouldPreventBlockDestruction());
        assertTrue(policy.shouldReduceParticles());
        assertEquals(1.5f, policy.scaleRadius(3.0f), 1e-6f);
    }
}
