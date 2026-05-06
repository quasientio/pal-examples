package com.quasient.pal.examples.cafeflow;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class RevenueTrackerTest {

    private RevenueTracker tracker;

    @BeforeEach
    void setUp() {
        tracker = new RevenueTracker();
    }

    @Test
    void initialStateIsEmpty() {
        assertEquals(0, tracker.getCompletedOrders());
        assertEquals(0.0, tracker.getTotalRevenue(), 0.001);
        assertEquals(0.0, tracker.getAverageOrderValue(), 0.001);
        assertTrue(tracker.getTopItems(5).isEmpty());
    }

    @Test
    void recordCompletedOrderIncreasesCount() {
        Order order = new Order(1, List.of(MenuItem.ESPRESSO));
        tracker.recordCompletedOrder(order);

        assertEquals(1, tracker.getCompletedOrders());
    }

    @Test
    void recordCompletedOrderAddsRevenue() {
        Order order = new Order(1, List.of(MenuItem.ESPRESSO, MenuItem.CROISSANT));
        tracker.recordCompletedOrder(order);

        double expectedRevenue = MenuItem.ESPRESSO.getPrice() + MenuItem.CROISSANT.getPrice();
        assertEquals(expectedRevenue, tracker.getTotalRevenue(), 0.001);
    }

    @Test
    void averageOrderValueIsCalculatedCorrectly() {
        Order order1 = new Order(1, List.of(MenuItem.ESPRESSO)); // 3.50
        Order order2 = new Order(2, List.of(MenuItem.SANDWICH)); // 7.50

        tracker.recordCompletedOrder(order1);
        tracker.recordCompletedOrder(order2);

        double expectedAverage = (3.50 + 7.50) / 2;
        assertEquals(expectedAverage, tracker.getAverageOrderValue(), 0.001);
    }

    @Test
    void topItemsAreSortedByCount() {
        Order order1 = new Order(1, List.of(MenuItem.LATTE, MenuItem.LATTE, MenuItem.ESPRESSO));
        Order order2 = new Order(2, List.of(MenuItem.LATTE, MenuItem.MUFFIN));

        tracker.recordCompletedOrder(order1);
        tracker.recordCompletedOrder(order2);

        List<Map.Entry<MenuItem, Integer>> topItems = tracker.getTopItems(3);

        assertEquals(3, topItems.size());
        assertEquals(MenuItem.LATTE, topItems.get(0).getKey());
        assertEquals(3, topItems.get(0).getValue()); // 3 lattes total
    }

    @Test
    void topItemsRespectsLimit() {
        Order order = new Order(1, List.of(
                MenuItem.ESPRESSO, MenuItem.LATTE, MenuItem.CAPPUCCINO,
                MenuItem.CROISSANT, MenuItem.MUFFIN, MenuItem.SANDWICH));
        tracker.recordCompletedOrder(order);

        List<Map.Entry<MenuItem, Integer>> topItems = tracker.getTopItems(2);
        assertEquals(2, topItems.size());
    }

    @Test
    void getItemCountReturnsCorrectCount() {
        Order order1 = new Order(1, List.of(MenuItem.LATTE, MenuItem.LATTE));
        Order order2 = new Order(2, List.of(MenuItem.LATTE, MenuItem.ESPRESSO));

        tracker.recordCompletedOrder(order1);
        tracker.recordCompletedOrder(order2);

        assertEquals(3, tracker.getItemCount(MenuItem.LATTE));
        assertEquals(1, tracker.getItemCount(MenuItem.ESPRESSO));
        assertEquals(0, tracker.getItemCount(MenuItem.SANDWICH));
    }

    @Test
    void multipleOrdersAccumulateCorrectly() {
        Order order1 = new Order(1, List.of(MenuItem.ESPRESSO, MenuItem.MUFFIN)); // 3.50 + 3.75 = 7.25
        Order order2 = new Order(2, List.of(MenuItem.LATTE, MenuItem.SANDWICH));  // 4.50 + 7.50 = 12.00
        Order order3 = new Order(3, List.of(MenuItem.CAPPUCCINO));                // 4.75

        tracker.recordCompletedOrder(order1);
        tracker.recordCompletedOrder(order2);
        tracker.recordCompletedOrder(order3);

        assertEquals(3, tracker.getCompletedOrders());
        assertEquals(24.00, tracker.getTotalRevenue(), 0.001);
        assertEquals(8.00, tracker.getAverageOrderValue(), 0.001);
    }
}
