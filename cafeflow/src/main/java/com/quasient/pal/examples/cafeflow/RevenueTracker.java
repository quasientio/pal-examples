package com.quasient.pal.examples.cafeflow;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Accumulates statistics from completed orders: total revenue, order count,
 * average order value, and per-item popularity.
 *
 * <p>Updated by {@link CafeFlowController#advanceOrder(int)} each time an
 * order reaches {@link OrderStatus#COMPLETED}. All state is in-memory.
 */
public class RevenueTracker {

    private int completedOrders;
    private double totalRevenue;
    private final Map<MenuItem, Integer> itemCounts = new LinkedHashMap<>();

    /** Records a completed order's revenue and item counts. */
    public void recordCompletedOrder(Order order) {
        completedOrders++;
        totalRevenue += order.getTotal();
        for (MenuItem item : order.getItems()) {
            itemCounts.merge(item, 1, Integer::sum);
        }
    }

    public int getCompletedOrders()    { return completedOrders; }
    public double getTotalRevenue()    { return totalRevenue; }

    public double getAverageOrderValue() {
        return completedOrders > 0 ? totalRevenue / completedOrders : 0;
    }

    /** Returns the top-selling items, descending by quantity. */
    public List<Map.Entry<MenuItem, Integer>> getTopItems(int limit) {
        return itemCounts.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    /** Returns the count for a specific item. */
    public int getItemCount(MenuItem item) {
        return itemCounts.getOrDefault(item, 0);
    }
}
