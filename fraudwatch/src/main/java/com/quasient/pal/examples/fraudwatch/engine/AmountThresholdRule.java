package com.quasient.pal.examples.fraudwatch.engine;

import com.quasient.pal.examples.fraudwatch.model.Transaction;
import java.util.List;

/**
 * Flags transactions with unusually large amounts.
 *
 * <pre>
 *   amount > $2 000  →  0.80
 *   amount > $1 000  →  0.50
 *   amount > $500    →  0.40
 *   amount > $200    →  0.15
 *   otherwise        →  0.00
 * </pre>
 */
public class AmountThresholdRule implements FraudRule {

    @Override
    public String getName() { return "Amount Threshold"; }

    @Override
    public double evaluate(Transaction tx, List<Transaction> history) {
        double amt = tx.getAmount();
        if (amt > 2000) return 0.80;
        if (amt > 1000) return 0.50;
        if (amt >  500) return 0.40;
        if (amt >  200) return 0.15;
        return 0.0;
    }
}
