package com.quasient.pal.examples.cafeflow;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OrderTest {

    @Test
    void newOrderHasNewStatus() {
        Order order = new Order(1, List.of(MenuItem.ESPRESSO));
        assertEquals(OrderStatus.NEW, order.getStatus());
    }

    @Test
    void orderIdIsSet() {
        Order order = new Order(42, List.of(MenuItem.LATTE));
        assertEquals(42, order.getId());
    }

    @Test
    void orderTotalIsCalculatedCorrectly() {
        Order order = new Order(1, List.of(MenuItem.ESPRESSO, MenuItem.CROISSANT));
        double expectedTotal = MenuItem.ESPRESSO.getPrice() + MenuItem.CROISSANT.getPrice();
        assertEquals(expectedTotal, order.getTotal(), 0.001);
    }

    @Test
    void orderWithMultipleOfSameItemCalculatesTotal() {
        Order order = new Order(1, List.of(MenuItem.LATTE, MenuItem.LATTE, MenuItem.LATTE));
        double expectedTotal = MenuItem.LATTE.getPrice() * 3;
        assertEquals(expectedTotal, order.getTotal(), 0.001);
    }

    @Test
    void orderItemsAreImmutable() {
        List<MenuItem> items = Arrays.asList(MenuItem.ESPRESSO, MenuItem.MUFFIN);
        Order order = new Order(1, items);

        assertThrows(UnsupportedOperationException.class, () -> {
            order.getItems().add(MenuItem.SANDWICH);
        });
    }

    @Test
    void advanceMovesFromNewToPreparing() {
        Order order = new Order(1, List.of(MenuItem.ESPRESSO));
        assertTrue(order.advance());
        assertEquals(OrderStatus.PREPARING, order.getStatus());
    }

    @Test
    void advanceMovesFromPreparingToReady() {
        Order order = new Order(1, List.of(MenuItem.ESPRESSO));
        order.advance(); // NEW -> PREPARING
        assertTrue(order.advance());
        assertEquals(OrderStatus.READY, order.getStatus());
    }

    @Test
    void advanceMovesFromReadyToCompleted() {
        Order order = new Order(1, List.of(MenuItem.ESPRESSO));
        order.advance(); // NEW -> PREPARING
        order.advance(); // PREPARING -> READY
        assertTrue(order.advance());
        assertEquals(OrderStatus.COMPLETED, order.getStatus());
    }

    @Test
    void advanceReturnsFalseWhenCompleted() {
        Order order = new Order(1, List.of(MenuItem.ESPRESSO));
        order.advance(); // NEW -> PREPARING
        order.advance(); // PREPARING -> READY
        order.advance(); // READY -> COMPLETED
        assertFalse(order.advance()); // Should return false
        assertEquals(OrderStatus.COMPLETED, order.getStatus());
    }

    @Test
    void summaryShowsSingleItem() {
        Order order = new Order(1, List.of(MenuItem.LATTE));
        assertEquals("Latte", order.getSummary());
    }

    @Test
    void summaryShowsMultipleItems() {
        Order order = new Order(1, List.of(MenuItem.LATTE, MenuItem.MUFFIN));
        assertEquals("Latte, Muffin", order.getSummary());
    }

    @Test
    void summaryGroupsDuplicateItems() {
        Order order = new Order(1, List.of(MenuItem.LATTE, MenuItem.LATTE, MenuItem.MUFFIN));
        assertEquals("2xLatte, Muffin", order.getSummary());
    }

    @Test
    void emptyOrderHasZeroTotal() {
        Order order = new Order(1, Collections.emptyList());
        assertEquals(0.0, order.getTotal(), 0.001);
        assertEquals("", order.getSummary());
    }
}
