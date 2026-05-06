package com.quasient.pal.examples.cafeflow;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Manages order creation and lifecycle transitions. Purely in-memory.
 */
public class OrderService {

    private int nextOrderId = 1;
    private final Map<Integer, Order> orders = new LinkedHashMap<>();

    /**
     * Creates a new order from the given items and places it in the pipeline
     * at {@link OrderStatus#NEW}.
     */
    public Order createOrder(List<MenuItem> items) {
        int id = nextOrderId++;
        Order order = new Order(id, items);
        orders.put(id, order);
        return order;
    }

    /**
     * Advances the order to its next pipeline stage.
     *
     * @return the updated order, or {@code null} if the order was not found
     *         or was already completed
     */
    public Order advanceOrder(int orderId) {
        Order order = orders.get(orderId);
        if (order != null && order.advance()) {
            return order;
        }
        return null;
    }

    /** Counts orders that have not yet reached {@link OrderStatus#COMPLETED}. */
    public int getActiveOrderCount() {
        return (int) orders.values().stream()
                .filter(o -> o.getStatus() != OrderStatus.COMPLETED)
                .count();
    }

    /** Returns the order with the given ID, or {@code null} if not found. */
    public Order getOrder(int orderId) {
        return orders.get(orderId);
    }

    /** Returns the total number of orders created. */
    public int getTotalOrderCount() {
        return orders.size();
    }
}
