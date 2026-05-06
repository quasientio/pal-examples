package com.quasient.pal.examples.fraudwatch.model;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class RiskAssessmentTest {

    private Transaction createTestTransaction(double amount) {
        return new Transaction(
            "TX-001", amount, "TestMerchant", "GROCERY",
            System.currentTimeMillis(), Transaction.Source.IMPORT
        );
    }

    @Test
    void constructor_setsTransaction() {
        Transaction tx = createTestTransaction(100.0);
        RiskAssessment assessment = new RiskAssessment(tx, 0.5, List.of("Rule1"));

        assertSame(tx, assessment.getTransaction());
    }

    @Test
    void constructor_capsScoreAtOne() {
        Transaction tx = createTestTransaction(100.0);
        RiskAssessment assessment = new RiskAssessment(tx, 1.5, List.of());

        assertEquals(1.0, assessment.getScore(), 0.001);
    }

    @Test
    void constructor_preservesScoreBelowOne() {
        Transaction tx = createTestTransaction(100.0);
        RiskAssessment assessment = new RiskAssessment(tx, 0.75, List.of());

        assertEquals(0.75, assessment.getScore(), 0.001);
    }

    @Test
    void decision_approveForLowRisk() {
        Transaction tx = createTestTransaction(100.0);
        RiskAssessment assessment = new RiskAssessment(tx, 0.15, List.of());

        assertEquals(RiskLevel.LOW, assessment.getLevel());
        assertEquals(RiskAssessment.Decision.APPROVE, assessment.getDecision());
    }

    @Test
    void decision_reviewForMediumRisk() {
        Transaction tx = createTestTransaction(100.0);
        RiskAssessment assessment = new RiskAssessment(tx, 0.45, List.of());

        assertEquals(RiskLevel.MEDIUM, assessment.getLevel());
        assertEquals(RiskAssessment.Decision.REVIEW, assessment.getDecision());
    }

    @Test
    void decision_flagForHighRisk() {
        Transaction tx = createTestTransaction(100.0);
        RiskAssessment assessment = new RiskAssessment(tx, 0.70, List.of());

        assertEquals(RiskLevel.HIGH, assessment.getLevel());
        assertEquals(RiskAssessment.Decision.FLAG, assessment.getDecision());
    }

    @Test
    void decision_flagForCriticalRisk() {
        Transaction tx = createTestTransaction(100.0);
        RiskAssessment assessment = new RiskAssessment(tx, 0.90, List.of());

        assertEquals(RiskLevel.CRITICAL, assessment.getLevel());
        assertEquals(RiskAssessment.Decision.FLAG, assessment.getDecision());
    }

    @Test
    void getTriggeredRules_returnsProvidedList() {
        Transaction tx = createTestTransaction(100.0);
        List<String> rules = List.of("Amount Threshold", "Category Risk");
        RiskAssessment assessment = new RiskAssessment(tx, 0.6, rules);

        assertEquals(rules, assessment.getTriggeredRules());
    }

    @Test
    void getScoreFormatted_formatsTwoDecimalPlaces() {
        Transaction tx = createTestTransaction(100.0);
        RiskAssessment assessment = new RiskAssessment(tx, 0.456, List.of());

        assertEquals("0.46", assessment.getScoreFormatted());
    }
}
