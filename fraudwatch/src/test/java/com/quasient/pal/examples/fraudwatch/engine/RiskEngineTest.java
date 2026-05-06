package com.quasient.pal.examples.fraudwatch.engine;

import com.quasient.pal.examples.fraudwatch.model.RiskAssessment;
import com.quasient.pal.examples.fraudwatch.model.RiskLevel;
import com.quasient.pal.examples.fraudwatch.model.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class RiskEngineTest {

    private RiskEngine engine;

    @BeforeEach
    void setUp() {
        engine = new RiskEngine();
    }

    private Transaction createTransaction(double amount, String category) {
        return new Transaction(
            "TX-001", amount, "Merchant", category,
            System.currentTimeMillis(), Transaction.Source.IMPORT
        );
    }

    private List<Transaction> createHistory(int count) {
        List<Transaction> history = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            history.add(createTransaction(10.0, "GROCERY"));
        }
        return history;
    }

    @Test
    void getRuleNames_returnsThreeRules() {
        List<String> names = engine.getRuleNames();
        assertEquals(3, names.size());
        assertTrue(names.contains("Amount Threshold"));
        assertTrue(names.contains("Category Risk"));
        assertTrue(names.contains("High Frequency"));
    }

    @Test
    void assess_noRulesTriggered_returnsZeroScore() {
        Transaction tx = createTransaction(50.0, "GROCERY");
        RiskAssessment result = engine.assess(tx, Collections.emptyList());

        assertEquals(0.0, result.getScore(), 0.001);
        assertEquals(RiskLevel.LOW, result.getLevel());
        assertEquals(RiskAssessment.Decision.APPROVE, result.getDecision());
        assertTrue(result.getTriggeredRules().isEmpty());
    }

    @Test
    void assess_singleRuleTriggered_returnsRuleScore() {
        // Amount > $200 triggers AmountThresholdRule (0.15)
        Transaction tx = createTransaction(250.0, "GROCERY");
        RiskAssessment result = engine.assess(tx, Collections.emptyList());

        assertEquals(0.15, result.getScore(), 0.001);
        assertEquals(1, result.getTriggeredRules().size());
        assertTrue(result.getTriggeredRules().contains("Amount Threshold"));
    }

    @Test
    void assess_twoRulesTriggered_addsBoost() {
        // Large ATM withdrawal: AmountThresholdRule (0.80) + CategoryRiskRule (0.70)
        // Composite = max(0.80, 0.70) + 0.15 * 1 = 0.95
        Transaction tx = createTransaction(2500.0, "ATM");
        RiskAssessment result = engine.assess(tx, Collections.emptyList());

        assertEquals(0.95, result.getScore(), 0.001);
        assertEquals(2, result.getTriggeredRules().size());
        assertTrue(result.getTriggeredRules().contains("Amount Threshold"));
        assertTrue(result.getTriggeredRules().contains("Category Risk"));
    }

    @Test
    void assess_threeRulesTriggered_cappedAtOne() {
        // Large ATM with high frequency:
        // AmountThresholdRule (0.80) + CategoryRiskRule (0.70) + HighFrequencyRule (0.30)
        // Composite = max(0.80, 0.70, 0.30) + 0.15 * 2 = 0.80 + 0.30 = 1.10 -> capped at 1.0
        Transaction tx = createTransaction(2500.0, "ATM");
        List<Transaction> history = createHistory(20);
        RiskAssessment result = engine.assess(tx, history);

        assertEquals(1.0, result.getScore(), 0.001);
        assertEquals(RiskLevel.CRITICAL, result.getLevel());
        assertEquals(3, result.getTriggeredRules().size());
    }

    @Test
    void assess_mediumAmount_reviewDecision() {
        // $600 electronics: AmountThresholdRule (0.40) + CategoryRiskRule (0.20)
        // Composite = 0.40 + 0.15 = 0.55
        Transaction tx = createTransaction(600.0, "ELECTRONICS");
        RiskAssessment result = engine.assess(tx, Collections.emptyList());

        assertEquals(0.55, result.getScore(), 0.001);
        assertEquals(RiskLevel.MEDIUM, result.getLevel());
        assertEquals(RiskAssessment.Decision.REVIEW, result.getDecision());
    }

    @Test
    void assess_highFrequencyOnly() {
        // Small grocery purchase with 20 prior transactions
        Transaction tx = createTransaction(10.0, "GROCERY");
        List<Transaction> history = createHistory(20);
        RiskAssessment result = engine.assess(tx, history);

        assertEquals(0.30, result.getScore(), 0.001);
        assertEquals(1, result.getTriggeredRules().size());
        assertTrue(result.getTriggeredRules().contains("High Frequency"));
    }

    @Test
    void assess_categoryRiskOnly() {
        // Small ATM withdrawal (under $200 threshold)
        Transaction tx = createTransaction(100.0, "ATM");
        RiskAssessment result = engine.assess(tx, Collections.emptyList());

        assertEquals(0.70, result.getScore(), 0.001);
        assertEquals(1, result.getTriggeredRules().size());
        assertTrue(result.getTriggeredRules().contains("Category Risk"));
        assertEquals(RiskLevel.HIGH, result.getLevel());
        assertEquals(RiskAssessment.Decision.FLAG, result.getDecision());
    }

    @Test
    void assess_transferCategory() {
        // $600 wire transfer: AmountThresholdRule (0.40) + CategoryRiskRule (0.60)
        // Composite = 0.60 + 0.15 = 0.75
        Transaction tx = createTransaction(600.0, "TRANSFER");
        RiskAssessment result = engine.assess(tx, Collections.emptyList());

        assertEquals(0.75, result.getScore(), 0.001);
        assertEquals(RiskLevel.HIGH, result.getLevel());
    }
}
