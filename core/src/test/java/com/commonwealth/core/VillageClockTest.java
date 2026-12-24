package com.commonwealth.core;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class VillageClockTest {
    @Test void aPlayerWithin128BlocksWakesAVillage() {
        assertTrue(VillageClock.near(100, -50, 100 + 127, -50));
        assertFalse(VillageClock.near(100, -50, 100 + 129, -50));
        assertTrue(VillageClock.near(100, -50, 100 + 90, -50 + 90), "127 away across");
        assertFalse(VillageClock.near(100, -50, 100 + 91, -50 + 91), "129 away across");
    }

    @Test void timeAwayIsNotCaughtUp() {
        VillageClock c = new VillageClock(0);
        c.pass(20);
        assertEquals(20, c.time());
        // nobody calls it while the village sleeps, and it knows no other time to compare with
        c.pass(20);
        assertEquals(40, c.time());
    }

    @Test void daysAreCountedFromOne() {
        assertEquals(1, new VillageClock(0).day());
        assertEquals(1, new VillageClock(23999).day());
        assertEquals(2, new VillageClock(24000).day());
    }

    @Test void brokenSavesStartAgain() { assertEquals(0, new VillageClock(-5).time()); }
}
