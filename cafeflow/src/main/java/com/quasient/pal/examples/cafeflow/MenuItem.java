package com.quasient.pal.examples.cafeflow;

/**
 * The cafe menu. Each item has a display name, price, icon, and category.
 */
public enum MenuItem {

    ESPRESSO("Espresso",   3.50, "\u2615", "Coffee"),
    LATTE("Latte",         4.50, "\u2615", "Coffee"),
    CAPPUCCINO("Cappuccino", 4.75, "\u2615", "Coffee"),
    CROISSANT("Croissant",  3.25, "\u273D", "Pastry"),
    MUFFIN("Muffin",       3.75, "\u2736", "Pastry"),
    SANDWICH("Sandwich",    7.50, "\u25A0", "Food");

    private final String displayName;
    private final double price;
    private final String icon;
    private final String category;

    MenuItem(String displayName, double price, String icon, String category) {
        this.displayName = displayName;
        this.price = price;
        this.icon = icon;
        this.category = category;
    }

    public String getDisplayName() { return displayName; }
    public double getPrice()       { return price; }
    public String getIcon()        { return icon; }
    public String getCategory()    { return category; }
}
