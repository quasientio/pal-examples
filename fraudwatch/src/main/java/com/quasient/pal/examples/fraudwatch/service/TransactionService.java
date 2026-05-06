package com.quasient.pal.examples.fraudwatch.service;

import com.quasient.pal.examples.fraudwatch.engine.RiskEngine;
import com.quasient.pal.examples.fraudwatch.model.RiskAssessment;
import com.quasient.pal.examples.fraudwatch.model.RiskLevel;
import com.quasient.pal.examples.fraudwatch.model.Transaction;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Central service: receives transactions, runs risk assessment, and tracks
 * statistics.  All state is in-memory.
 */
public class TransactionService {

    private final RiskEngine riskEngine;
    private final List<Transaction> history = new ArrayList<>();
    private final List<RiskAssessment> assessments = new ArrayList<>();

    // Statistics
    private int totalProcessed = 0;
    private int totalFlagged = 0;
    private int totalImported = 0;
    private int totalManual = 0;
    private final Map<RiskLevel, Integer> riskDistribution = new HashMap<>();
    private final Map<String, Integer> ruleActivations = new HashMap<>();

    private int manualSequence = 0;

    public TransactionService() {
        this.riskEngine = new RiskEngine();
        for (RiskLevel level : RiskLevel.values()) {
            riskDistribution.put(level, 0);
        }
        for (String name : riskEngine.getRuleNames()) {
            ruleActivations.put(name, 0);
        }
    }

    /**
     * Create a Transaction from manual entry fields.
     *
     * @return the constructed Transaction (not yet assessed)
     */
    public Transaction createManualTransaction(
            double amount, String merchant, String category) {
        manualSequence++;
        String id = String.format("MAN-%04d", manualSequence);
        return new Transaction(id, amount, merchant, category,
                System.currentTimeMillis(), Transaction.Source.MANUAL);
    }

    /**
     * Assess and record a transaction. This is the core pipeline step.
     *
     * @return the risk assessment produced by the engine
     */
    public RiskAssessment processTransaction(Transaction tx) {
        RiskAssessment assessment = riskEngine.assess(tx, history);

        // Update bookkeeping
        history.add(tx);
        assessments.add(assessment);
        totalProcessed++;

        if (tx.getSource() == Transaction.Source.IMPORT) {
            totalImported++;
        } else {
            totalManual++;
        }

        if (assessment.getDecision() == RiskAssessment.Decision.FLAG) {
            totalFlagged++;
        }

        riskDistribution.merge(assessment.getLevel(), 1, Integer::sum);

        for (String rule : assessment.getTriggeredRules()) {
            ruleActivations.merge(rule, 1, Integer::sum);
        }

        return assessment;
    }

    // ── Accessors for dashboard ──────────────────────────────────────

    public int getTotalProcessed()   { return totalProcessed; }
    public int getTotalFlagged()     { return totalFlagged; }
    public int getTotalImported()    { return totalImported; }
    public int getTotalManual()      { return totalManual; }

    public double getApprovalRate() {
        if (totalProcessed == 0) return 0;
        return (double)(totalProcessed - totalFlagged) / totalProcessed * 100;
    }

    public double getAverageScore() {
        if (assessments.isEmpty()) return 0;
        double sum = 0;
        for (RiskAssessment a : assessments) sum += a.getScore();
        return sum / assessments.size();
    }

    public Map<RiskLevel, Integer> getRiskDistribution() {
        return riskDistribution;
    }

    public Map<String, Integer> getRuleActivations() {
        return ruleActivations;
    }

    public RiskEngine getRiskEngine() { return riskEngine; }
}
