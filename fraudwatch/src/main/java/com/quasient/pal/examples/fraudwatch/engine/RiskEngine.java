package com.quasient.pal.examples.fraudwatch.engine;

import com.quasient.pal.examples.fraudwatch.model.RiskAssessment;
import com.quasient.pal.examples.fraudwatch.model.Transaction;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Evaluates all rules and computes a composite risk score.
 *
 * <p>Composite formula: take the <b>maximum</b> individual rule score,
 * then add a 0.15 boost for every additional triggered rule.  This means a
 * transaction that triggers multiple rules always scores higher than one
 * that triggers a single rule.
 */
public class RiskEngine {

    private final List<FraudRule> rules;

    public RiskEngine() {
        this.rules = Arrays.asList(
            new AmountThresholdRule(),
            new CategoryRiskRule(),
            new HighFrequencyRule()
        );
    }

    /**
     * Score a transaction against all rules.
     *
     * @param tx      the transaction to assess
     * @param history all previously processed transactions
     * @return a complete risk assessment
     */
    public RiskAssessment assess(Transaction tx, List<Transaction> history) {
        double maxScore = 0.0;
        int triggeredCount = 0;
        List<String> triggeredRules = new ArrayList<>();

        for (FraudRule rule : rules) {
            double score = rule.evaluate(tx, history);
            if (score > 0.0) {
                triggeredRules.add(rule.getName());
                triggeredCount++;
                if (score > maxScore) {
                    maxScore = score;
                }
            }
        }

        // Boost for multiple concurrent triggers
        double composite = maxScore;
        if (triggeredCount > 1) {
            composite += 0.15 * (triggeredCount - 1);
        }
        composite = Math.min(composite, 1.0);

        return new RiskAssessment(tx, composite, triggeredRules);
    }

    /** Returns the ordered list of rule names (for chart labels). */
    public List<String> getRuleNames() {
        List<String> names = new ArrayList<>();
        for (FraudRule r : rules) names.add(r.getName());
        return names;
    }
}
