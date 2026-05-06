package com.quasient.pal.examples.fraudwatch.model;

public enum RiskLevel {
    LOW     (0.00, 0.30, "#2ecc71", "[L]"),
    MEDIUM  (0.30, 0.60, "#f1c40f", "[M]"),
    HIGH    (0.60, 0.85, "#e74c3c", "[H]"),
    CRITICAL(0.85, 1.01, "#9b59b6", "[!]");

    private final double min;
    private final double max;
    private final String color;
    private final String emoji;

    RiskLevel(double min, double max, String color, String emoji) {
        this.min = min;
        this.max = max;
        this.color = color;
        this.emoji = emoji;
    }

    public String getColor() { return color; }
    public String getEmoji() { return emoji; }

    public static RiskLevel fromScore(double score) {
        for (RiskLevel level : values()) {
            if (score >= level.min && score < level.max) return level;
        }
        return CRITICAL;
    }
}
