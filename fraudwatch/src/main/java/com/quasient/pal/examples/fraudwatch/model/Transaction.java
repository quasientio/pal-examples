package com.quasient.pal.examples.fraudwatch.model;

public class Transaction {

    public enum Source { IMPORT, MANUAL }

    private final String id;
    private final double amount;
    private final String merchant;
    private final String category;
    private final long timestamp;
    private final Source source;

    public Transaction(String id, double amount, String merchant,
                       String category, long timestamp, Source source) {
        this.id = id;
        this.amount = amount;
        this.merchant = merchant;
        this.category = category;
        this.timestamp = timestamp;
        this.source = source;
    }

    public String getId()       { return id; }
    public double getAmount()   { return amount; }
    public String getMerchant() { return merchant; }
    public String getCategory() { return category; }
    public long getTimestamp()   { return timestamp; }
    public Source getSource()    { return source; }

    @Override
    public String toString() {
        return String.format("TX[%s $%.2f %s (%s)]", id, amount, merchant, category);
    }
}
