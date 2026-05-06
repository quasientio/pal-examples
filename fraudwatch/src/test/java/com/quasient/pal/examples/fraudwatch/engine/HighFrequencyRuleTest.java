package com.quasient.pal.examples.fraudwatch.engine;

import com.quasient.pal.examples.fraudwatch.model.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class HighFrequencyRuleTest {

    private HighFrequencyRule rule;

    @BeforeEach
    void setUp() {
        rule = new HighFrequencyRule();
    }

    private Transaction createTransaction() {
        return new Transaction(
            "TX-001", 100.0, "Merchant", "GROCERY",
            System.currentTimeMillis(), Transaction.Source.IMPORT
        );
    }

    private List<Transaction> createHistory(int count) {
        List<Transaction> history = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            history.add(createTransaction());
        }
        return history;
    }

    @Test
    void getName_returnsHighFrequency() {
        assertEquals("High Frequency", rule.getName());
    }

    @Test
    void evaluate_emptyHistory_returnsZero() {
        Transaction tx = createTransaction();
        assertEquals(0.0, rule.evaluate(tx, Collections.emptyList()), 0.001);
    }

    @Test
    void evaluate_under12_returnsZero() {
        Transaction tx = createTransaction();
        List<Transaction> history = createHistory(11);
        assertEquals(0.0, rule.evaluate(tx, history), 0.001);
    }

    @Test
    void evaluate_exactly12_returnsLowScore() {
        Transaction tx = createTransaction();
        List<Transaction> history = createHistory(12);
        assertEquals(0.10, rule.evaluate(tx, history), 0.001);
    }

    @Test
    void evaluate_between12and18_returnsLowScore() {
        Transaction tx = createTransaction();
        List<Transaction> history = createHistory(15);
        assertEquals(0.10, rule.evaluate(tx, history), 0.001);
    }

    @Test
    void evaluate_exactly18_returnsHighScore() {
        Transaction tx = createTransaction();
        List<Transaction> history = createHistory(18);
        assertEquals(0.30, rule.evaluate(tx, history), 0.001);
    }

    @Test
    void evaluate_over18_returnsHighScore() {
        Transaction tx = createTransaction();
        List<Transaction> history = createHistory(25);
        assertEquals(0.30, rule.evaluate(tx, history), 0.001);
    }

    @Test
    void evaluate_ignoresTransactionAmount() {
        Transaction tx = new Transaction(
            "TX-001", 10000.0, "Merchant", "ATM",
            System.currentTimeMillis(), Transaction.Source.IMPORT
        );
        List<Transaction> history = createHistory(5);
        // Should still return 0 because history count < 12
        assertEquals(0.0, rule.evaluate(tx, history), 0.001);
    }
}
