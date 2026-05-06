package com.quasient.pal.examples.fraudwatch.engine;

import com.quasient.pal.examples.fraudwatch.model.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class CategoryRiskRuleTest {

    private CategoryRiskRule rule;
    private List<Transaction> emptyHistory;

    @BeforeEach
    void setUp() {
        rule = new CategoryRiskRule();
        emptyHistory = Collections.emptyList();
    }

    private Transaction createTransaction(String category) {
        return new Transaction(
            "TX-001", 100.0, "Merchant", category,
            System.currentTimeMillis(), Transaction.Source.IMPORT
        );
    }

    @Test
    void getName_returnsCategoryRisk() {
        assertEquals("Category Risk", rule.getName());
    }

    @Test
    void evaluate_atm_returnsHighestRisk() {
        Transaction tx = createTransaction("ATM");
        assertEquals(0.70, rule.evaluate(tx, emptyHistory), 0.001);
    }

    @Test
    void evaluate_transfer_returnsHighRisk() {
        Transaction tx = createTransaction("TRANSFER");
        assertEquals(0.60, rule.evaluate(tx, emptyHistory), 0.001);
    }

    @Test
    void evaluate_electronics_returnsMediumRisk() {
        Transaction tx = createTransaction("ELECTRONICS");
        assertEquals(0.20, rule.evaluate(tx, emptyHistory), 0.001);
    }

    @Test
    void evaluate_travel_returnsLowRisk() {
        Transaction tx = createTransaction("TRAVEL");
        assertEquals(0.10, rule.evaluate(tx, emptyHistory), 0.001);
    }

    @Test
    void evaluate_entertainment_returnsZero() {
        Transaction tx = createTransaction("ENTERTAINMENT");
        assertEquals(0.0, rule.evaluate(tx, emptyHistory), 0.001);
    }

    @Test
    void evaluate_dining_returnsZero() {
        Transaction tx = createTransaction("DINING");
        assertEquals(0.0, rule.evaluate(tx, emptyHistory), 0.001);
    }

    @Test
    void evaluate_grocery_returnsZero() {
        Transaction tx = createTransaction("GROCERY");
        assertEquals(0.0, rule.evaluate(tx, emptyHistory), 0.001);
    }

    @Test
    void evaluate_caseInsensitive() {
        Transaction txLower = createTransaction("atm");
        Transaction txMixed = createTransaction("Atm");

        assertEquals(0.70, rule.evaluate(txLower, emptyHistory), 0.001);
        assertEquals(0.70, rule.evaluate(txMixed, emptyHistory), 0.001);
    }

    @Test
    void evaluate_unknownCategory_returnsZero() {
        Transaction tx = createTransaction("UNKNOWN");
        assertEquals(0.0, rule.evaluate(tx, emptyHistory), 0.001);
    }
}
