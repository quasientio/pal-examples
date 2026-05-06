package com.quasient.pal.examples.fraudwatch.engine;

import com.quasient.pal.examples.fraudwatch.model.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class AmountThresholdRuleTest {

    private AmountThresholdRule rule;
    private List<Transaction> emptyHistory;

    @BeforeEach
    void setUp() {
        rule = new AmountThresholdRule();
        emptyHistory = Collections.emptyList();
    }

    private Transaction createTransaction(double amount) {
        return new Transaction(
            "TX-001", amount, "Merchant", "GROCERY",
            System.currentTimeMillis(), Transaction.Source.IMPORT
        );
    }

    @Test
    void getName_returnsAmountThreshold() {
        assertEquals("Amount Threshold", rule.getName());
    }

    @Test
    void evaluate_over2000_returnsHighScore() {
        Transaction tx = createTransaction(2500.0);
        assertEquals(0.80, rule.evaluate(tx, emptyHistory), 0.001);
    }

    @Test
    void evaluate_exactly2000_returnsMiddleHighScore() {
        Transaction tx = createTransaction(2000.0);
        // Exactly 2000 should fall into the 1000-2000 range
        assertEquals(0.50, rule.evaluate(tx, emptyHistory), 0.001);
    }

    @Test
    void evaluate_over1000_returnsMiddleHighScore() {
        Transaction tx = createTransaction(1500.0);
        assertEquals(0.50, rule.evaluate(tx, emptyHistory), 0.001);
    }

    @Test
    void evaluate_over500_returnsMediumScore() {
        Transaction tx = createTransaction(750.0);
        assertEquals(0.40, rule.evaluate(tx, emptyHistory), 0.001);
    }

    @Test
    void evaluate_over200_returnsLowScore() {
        Transaction tx = createTransaction(300.0);
        assertEquals(0.15, rule.evaluate(tx, emptyHistory), 0.001);
    }

    @Test
    void evaluate_under200_returnsZero() {
        Transaction tx = createTransaction(150.0);
        assertEquals(0.0, rule.evaluate(tx, emptyHistory), 0.001);
    }

    @Test
    void evaluate_smallAmount_returnsZero() {
        Transaction tx = createTransaction(10.0);
        assertEquals(0.0, rule.evaluate(tx, emptyHistory), 0.001);
    }

    @Test
    void evaluate_ignoresHistory() {
        Transaction tx = createTransaction(100.0);
        List<Transaction> history = List.of(
            createTransaction(5000.0),
            createTransaction(3000.0)
        );
        // History should not affect the score
        assertEquals(0.0, rule.evaluate(tx, history), 0.001);
    }
}
