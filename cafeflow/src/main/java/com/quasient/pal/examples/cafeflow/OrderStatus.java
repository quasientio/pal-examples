package com.quasient.pal.examples.cafeflow;

/**
 * Order lifecycle stages, displayed as pipeline columns in the UI.
 */
public enum OrderStatus {

    NEW("New",             "\u25B6"),
    PREPARING("Preparing", "\u2699"),
    READY("Ready",         "\u2713"),
    COMPLETED("Completed", "\u2714");

    private final String displayName;
    private final String icon;

    OrderStatus(String displayName, String icon) {
        this.displayName = displayName;
        this.icon = icon;
    }

    public String getDisplayName() { return displayName; }
    public String getIcon()        { return icon; }

    /** Returns the next stage, or {@code null} if already completed. */
    public OrderStatus next() {
        return switch (this) {
            case NEW       -> PREPARING;
            case PREPARING -> READY;
            case READY     -> COMPLETED;
            case COMPLETED -> null;
        };
    }
}
