package com.quasient.pal.examples.fraudwatch.model;

import java.util.List;

public class RiskAssessment {

    public enum Decision { APPROVE, REVIEW, FLAG }

    private final Transaction transaction;
    private final double score;
    private final RiskLevel level;
    private final Decision decision;
    private final List<String> triggeredRules;

    public RiskAssessment(Transaction transaction, double score,
                          List<String> triggeredRules) {
        this.transaction = transaction;
        this.score = Math.min(score, 1.0);
        this.level = RiskLevel.fromScore(this.score);
        this.triggeredRules = triggeredRules;

        if (this.level == RiskLevel.LOW) {
            this.decision = Decision.APPROVE;
        } else if (this.level == RiskLevel.MEDIUM) {
            this.decision = Decision.REVIEW;
        } else {
            this.decision = Decision.FLAG;
        }
    }

    public Transaction getTransaction()      { return transaction; }
    public double getScore()                 { return score; }
    public RiskLevel getLevel()              { return level; }
    public Decision getDecision()            { return decision; }
    public List<String> getTriggeredRules()  { return triggeredRules; }

    public String getScoreFormatted() {
        return String.format("%.2f", score);
    }
}
