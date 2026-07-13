package com.vanillatweaks.trim;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TrimLoadoutTest {
    @Test
    void tierThresholdsFollowTheGlobalRule() {
        assertEquals(0, TrimLoadout.tier(0));
        assertEquals(0, TrimLoadout.tier(1));
        assertEquals(1, TrimLoadout.tier(2));
        assertEquals(1, TrimLoadout.tier(3));
        assertEquals(2, TrimLoadout.tier(4));
    }
}
