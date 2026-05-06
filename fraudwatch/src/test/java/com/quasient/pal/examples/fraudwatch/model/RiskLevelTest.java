package com.quasient.pal.examples.fraudwatch.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RiskLevelTest {

    @Test
    void fromScore_lowRange() {
        assertEquals(RiskLevel.LOW, RiskLevel.fromScore(0.0));
        assertEquals(RiskLevel.LOW, RiskLevel.fromScore(0.15));
        assertEquals(RiskLevel.LOW, RiskLevel.fromScore(0.29));
    }

    @Test
    void fromScore_mediumRange() {
        assertEquals(RiskLevel.MEDIUM, RiskLevel.fromScore(0.30));
        assertEquals(RiskLevel.MEDIUM, RiskLevel.fromScore(0.45));
        assertEquals(RiskLevel.MEDIUM, RiskLevel.fromScore(0.59));
    }

    @Test
    void fromScore_highRange() {
        assertEquals(RiskLevel.HIGH, RiskLevel.fromScore(0.60));
        assertEquals(RiskLevel.HIGH, RiskLevel.fromScore(0.72));
        assertEquals(RiskLevel.HIGH, RiskLevel.fromScore(0.84));
    }

    @Test
    void fromScore_criticalRange() {
        assertEquals(RiskLevel.CRITICAL, RiskLevel.fromScore(0.85));
        assertEquals(RiskLevel.CRITICAL, RiskLevel.fromScore(0.95));
        assertEquals(RiskLevel.CRITICAL, RiskLevel.fromScore(1.0));
    }

    @Test
    void fromScore_aboveOneReturnsCritical() {
        assertEquals(RiskLevel.CRITICAL, RiskLevel.fromScore(1.5));
    }

    @Test
    void getColor_returnsExpectedValues() {
        assertEquals("#2ecc71", RiskLevel.LOW.getColor());
        assertEquals("#f1c40f", RiskLevel.MEDIUM.getColor());
        assertEquals("#e74c3c", RiskLevel.HIGH.getColor());
        assertEquals("#9b59b6", RiskLevel.CRITICAL.getColor());
    }

    @Test
    void getEmoji_returnsExpectedValues() {
        assertEquals("[L]", RiskLevel.LOW.getEmoji());
        assertEquals("[M]", RiskLevel.MEDIUM.getEmoji());
        assertEquals("[H]", RiskLevel.HIGH.getEmoji());
        assertEquals("[!]", RiskLevel.CRITICAL.getEmoji());
    }
}
