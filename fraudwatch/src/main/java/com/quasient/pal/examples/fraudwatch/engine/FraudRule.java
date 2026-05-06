package com.quasient.pal.examples.fraudwatch.engine;

import com.quasient.pal.examples.fraudwatch.model.Transaction;
import java.util.List;

/**
 * A single scoring rule. Returns a score between 0.0 (no risk) and 1.0
 * (maximum risk), or 0.0 if the rule does not apply.
 */
public interface FraudRule {

    /** Human-readable rule name shown in the dashboard. */
    String getName();

    /**
     * Evaluate a transaction against this rule.
     *
     * @param tx      the transaction to score
     * @param history all previously processed transactions (oldest first)
     * @return a score in [0.0, 1.0], or 0.0 if the rule does not trigger
     */
    double evaluate(Transaction tx, List<Transaction> history);
}
