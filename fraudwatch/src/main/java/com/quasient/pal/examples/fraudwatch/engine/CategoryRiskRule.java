package com.quasient.pal.examples.fraudwatch.engine;

import com.quasient.pal.examples.fraudwatch.model.Transaction;
import java.util.List;
import java.util.Map;

/**
 * Assigns risk based on merchant category. Some categories are inherently
 * higher-risk for fraud (ATM withdrawals, wire transfers).
 */
public class CategoryRiskRule implements FraudRule {

    private static final Map<String, Double> RISK_BY_CATEGORY = Map.of(
        "ATM",           0.70,
        "TRANSFER",      0.60,
        "ELECTRONICS",   0.20,
        "TRAVEL",        0.10,
        "ENTERTAINMENT", 0.0,
        "DINING",        0.0,
        "GROCERY",       0.0
    );

    @Override
    public String getName() { return "Category Risk"; }

    @Override
    public double evaluate(Transaction tx, List<Transaction> history) {
        return RISK_BY_CATEGORY.getOrDefault(
                tx.getCategory().toUpperCase(), 0.0);
    }
}
