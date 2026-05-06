package com.quasient.pal.examples.fraudwatch.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TransactionTest {

    @Test
    void constructor_setsAllFields() {
        long timestamp = System.currentTimeMillis();
        Transaction tx = new Transaction(
            "TX-001", 100.50, "TestMerchant", "GROCERY",
            timestamp, Transaction.Source.IMPORT
        );

        assertEquals("TX-001", tx.getId());
        assertEquals(100.50, tx.getAmount(), 0.001);
        assertEquals("TestMerchant", tx.getMerchant());
        assertEquals("GROCERY", tx.getCategory());
        assertEquals(timestamp, tx.getTimestamp());
        assertEquals(Transaction.Source.IMPORT, tx.getSource());
    }

    @Test
    void source_enumValues() {
        assertEquals(2, Transaction.Source.values().length);
        assertNotNull(Transaction.Source.IMPORT);
        assertNotNull(Transaction.Source.MANUAL);
    }

    @Test
    void toString_formatsCorrectly() {
        Transaction tx = new Transaction(
            "TX-001", 125.99, "Amazon", "ELECTRONICS",
            System.currentTimeMillis(), Transaction.Source.MANUAL
        );

        String result = tx.toString();
        assertTrue(result.contains("TX-001"));
        assertTrue(result.contains("125.99"));
        assertTrue(result.contains("Amazon"));
        assertTrue(result.contains("ELECTRONICS"));
    }

    @Test
    void manualSource() {
        Transaction tx = new Transaction(
            "MAN-001", 50.00, "LocalStore", "DINING",
            System.currentTimeMillis(), Transaction.Source.MANUAL
        );

        assertEquals(Transaction.Source.MANUAL, tx.getSource());
    }
}
