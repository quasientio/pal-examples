package com.quasient.pal.examples.fraudwatch.engine;

import com.quasient.pal.examples.fraudwatch.model.Transaction;
import java.util.List;

/**
 * Flags elevated transaction volume. This rule is based on history
 * <em>count</em> rather than wall-clock time so that scores are deterministic.
 *
 * <pre>
 *   18+ prior transactions  →  0.30
 *   12+ prior transactions  →  0.10
 *   otherwise               →  0.00
 * </pre>
 */
public class HighFrequencyRule implements FraudRule {

    @Override
    public String getName() { return "High Frequency"; }

    @Override
    public double evaluate(Transaction tx, List<Transaction> history) {
        int count = history.size();
        if (count >= 18) return 0.30;
        if (count >= 12) return 0.10;
        return 0.0;
    }
}
