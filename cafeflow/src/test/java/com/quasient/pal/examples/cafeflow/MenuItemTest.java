package com.quasient.pal.examples.cafeflow;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MenuItemTest {

    @Test
    void allMenuItemsHaveValidProperties() {
        for (MenuItem item : MenuItem.values()) {
            assertNotNull(item.getDisplayName());
            assertFalse(item.getDisplayName().isEmpty());
            assertTrue(item.getPrice() > 0);
            assertNotNull(item.getIcon());
            assertNotNull(item.getCategory());
        }
    }

    @Test
    void espressoHasCorrectProperties() {
        MenuItem espresso = MenuItem.ESPRESSO;
        assertEquals("Espresso", espresso.getDisplayName());
        assertEquals(3.50, espresso.getPrice(), 0.001);
        assertEquals("Coffee", espresso.getCategory());
    }

    @Test
    void sandwichIsMostExpensive() {
        double maxPrice = 0;
        MenuItem mostExpensive = null;
        for (MenuItem item : MenuItem.values()) {
            if (item.getPrice() > maxPrice) {
                maxPrice = item.getPrice();
                mostExpensive = item;
            }
        }
        assertEquals(MenuItem.SANDWICH, mostExpensive);
        assertEquals(7.50, maxPrice, 0.001);
    }

    @Test
    void categoriesAreValid() {
        assertEquals("Coffee", MenuItem.ESPRESSO.getCategory());
        assertEquals("Coffee", MenuItem.LATTE.getCategory());
        assertEquals("Coffee", MenuItem.CAPPUCCINO.getCategory());
        assertEquals("Pastry", MenuItem.CROISSANT.getCategory());
        assertEquals("Pastry", MenuItem.MUFFIN.getCategory());
        assertEquals("Food", MenuItem.SANDWICH.getCategory());
    }
}
