package com.quasient.pal.examples.cafeflow;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OrderStatusTest {

    @Test
    void newAdvancesToPreparing() {
        assertEquals(OrderStatus.PREPARING, OrderStatus.NEW.next());
    }

    @Test
    void preparingAdvancesToReady() {
        assertEquals(OrderStatus.READY, OrderStatus.PREPARING.next());
    }

    @Test
    void readyAdvancesToCompleted() {
        assertEquals(OrderStatus.COMPLETED, OrderStatus.READY.next());
    }

    @Test
    void completedHasNoNextStatus() {
        assertNull(OrderStatus.COMPLETED.next());
    }

    @Test
    void allStatusesHaveDisplayNames() {
        for (OrderStatus status : OrderStatus.values()) {
            assertNotNull(status.getDisplayName());
            assertFalse(status.getDisplayName().isEmpty());
        }
    }

    @Test
    void allStatusesHaveIcons() {
        for (OrderStatus status : OrderStatus.values()) {
            assertNotNull(status.getIcon());
            assertFalse(status.getIcon().isEmpty());
        }
    }

    @Test
    void statusTransitionOrder() {
        OrderStatus status = OrderStatus.NEW;
        assertEquals(OrderStatus.NEW, status);

        status = status.next();
        assertEquals(OrderStatus.PREPARING, status);

        status = status.next();
        assertEquals(OrderStatus.READY, status);

        status = status.next();
        assertEquals(OrderStatus.COMPLETED, status);

        assertNull(status.next());
    }
}
