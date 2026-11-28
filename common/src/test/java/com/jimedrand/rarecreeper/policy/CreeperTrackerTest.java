package com.jimedrand.rarecreeper.policy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CreeperTrackerTest {

    @Test
    void addAndRemove_neverDropsBelowZero() {
        CreeperTracker tracker = new CreeperTracker();
        String overworld = "minecraft:overworld";

        tracker.onCreeperAdded(overworld);
        tracker.onCreeperAdded(overworld);
        assertEquals(2, tracker.getCount(overworld));

        tracker.onCreeperRemoved(overworld);
        tracker.onCreeperRemoved(overworld);
        tracker.onCreeperRemoved(overworld);
        assertEquals(0, tracker.getCount(overworld));
    }

    @Test
    void resync_respectsIntervalAndOverwritesDrift() {
        CreeperTracker tracker = new CreeperTracker();
        String overworld = "minecraft:overworld";

        assertTrue(tracker.needsResync(overworld, 10L));
        tracker.syncCount(overworld, 3, 10L);
        assertEquals(3, tracker.getCount(overworld));
        assertFalse(tracker.needsResync(overworld, 50L));
        assertTrue(tracker.needsResync(overworld, 110L));
    }
}
