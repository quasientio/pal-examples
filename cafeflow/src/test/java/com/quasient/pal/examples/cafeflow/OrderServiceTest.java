package com.quasient.pal.examples.cafeflow;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OrderServiceTest {

    private OrderService service;

    @BeforeEach
    void setUp() {
        service = new OrderService();
    }

    @Test
    void createOrderAssignsIncrementingIds() {
        Order order1 = service.createOrder(List.of(MenuItem.ESPRESSO));
        Order order2 = service.createOrder(List.of(MenuItem.LATTE));
        Order order3 = service.createOrder(List.of(MenuItem.CAPPUCCINO));

        assertEquals(1, order1.getId());
        assertEquals(2, order2.getId());
        assertEquals(3, order3.getId());
    }

    @Test
    void createOrderSetsStatusToNew() {
        Order order = service.createOrder(List.of(MenuItem.ESPRESSO));
        assertEquals(OrderStatus.NEW, order.getStatus());
    }

    @Test
    void advanceOrderMovesStatusForward() {
        Order order = service.createOrder(List.of(MenuItem.ESPRESSO));
        int orderId = order.getId();

        Order advanced = service.advanceOrder(orderId);
        assertNotNull(advanced);
        assertEquals(OrderStatus.PREPARING, advanced.getStatus());
    }

    @Test
    void advanceOrderReturnsNullForUnknownId() {
        Order result = service.advanceOrder(999);
        assertNull(result);
    }

    @Test
    void advanceOrderReturnsNullWhenAlreadyCompleted() {
        Order order = service.createOrder(List.of(MenuItem.ESPRESSO));
        int orderId = order.getId();

        service.advanceOrder(orderId); // NEW -> PREPARING
        service.advanceOrder(orderId); // PREPARING -> READY
        service.advanceOrder(orderId); // READY -> COMPLETED

        Order result = service.advanceOrder(orderId);
        assertNull(result);
    }

    @Test
    void getActiveOrderCountExcludesCompleted() {
        service.createOrder(List.of(MenuItem.ESPRESSO)); // Order 1
        service.createOrder(List.of(MenuItem.LATTE));    // Order 2
        service.createOrder(List.of(MenuItem.MUFFIN));   // Order 3

        assertEquals(3, service.getActiveOrderCount());

        // Complete order 1
        service.advanceOrder(1); // PREPARING
        service.advanceOrder(1); // READY
        service.advanceOrder(1); // COMPLETED

        assertEquals(2, service.getActiveOrderCount());
    }

    @Test
    void getOrderReturnsCorrectOrder() {
        Order created = service.createOrder(List.of(MenuItem.SANDWICH));
        Order retrieved = service.getOrder(created.getId());

        assertSame(created, retrieved);
    }

    @Test
    void getOrderReturnsNullForUnknownId() {
        assertNull(service.getOrder(999));
    }

    @Test
    void getTotalOrderCountReturnsAllOrders() {
        assertEquals(0, service.getTotalOrderCount());

        service.createOrder(List.of(MenuItem.ESPRESSO));
        assertEquals(1, service.getTotalOrderCount());

        service.createOrder(List.of(MenuItem.LATTE));
        assertEquals(2, service.getTotalOrderCount());

        // Completing an order doesn't remove it from the count
        service.advanceOrder(1);
        service.advanceOrder(1);
        service.advanceOrder(1);
        assertEquals(2, service.getTotalOrderCount());
    }

    @Test
    void orderItemsArePreserved() {
        List<MenuItem> items = List.of(MenuItem.LATTE, MenuItem.CROISSANT, MenuItem.MUFFIN);
        Order order = service.createOrder(items);

        assertEquals(items.size(), order.getItems().size());
        assertTrue(order.getItems().containsAll(items));
    }
}
