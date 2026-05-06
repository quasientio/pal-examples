package com.quasient.pal.examples.cafeflow;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * The bridge between UI events and domain logic.
 *
 * <p>Each method performs two things in sequence:
 * <ol>
 *   <li>Domain state change (via {@link OrderService} / {@link RevenueTracker})</li>
 *   <li>UI update (via {@link CafeFlowApp} methods that use {@code Platform.runLater})</li>
 * </ol>
 */
public class CafeFlowController {

    private final OrderService orderService;
    private final RevenueTracker revenueTracker;
    private final List<MenuItem> currentItems = new ArrayList<>();
    private CafeFlowApp app;

    public CafeFlowController() {
        this.orderService = new OrderService();
        this.revenueTracker = new RevenueTracker();
    }

    /** Called once from {@link CafeFlowApp#start} to wire the UI reference. */
    public void setApp(CafeFlowApp app) {
        this.app = app;
    }

    // ------------------------------------------------------------------
    // Each method handles a single user action
    // ------------------------------------------------------------------

    /** User tapped a menu-item tile. */
    public void addItem(MenuItem item) {
        currentItems.add(item);
        app.refreshCurrentOrder(formatCurrentItems(), currentTotal());
        app.addActivityEntry("Added " + item.getIcon() + " " + item.getDisplayName());
    }

    /** User tapped "Clear". */
    public void clearOrder() {
        currentItems.clear();
        app.refreshCurrentOrder(Collections.emptyList(), 0.0);
        app.addActivityEntry("Current order cleared");
    }

    /** User tapped "Place Order". */
    public void placeOrder() {
        if (currentItems.isEmpty()) return;

        Order order = orderService.createOrder(new ArrayList<>(currentItems));
        currentItems.clear();

        app.addOrderCard(order);
        app.refreshCurrentOrder(Collections.emptyList(), 0.0);
        app.refreshStats(revenueTracker);
        app.addActivityEntry("\u25B6 Order #" + order.getId()
                + " placed \u2014 " + order.getSummary()
                + " ($" + String.format("%.2f", order.getTotal()) + ")");
    }

    /** User tapped "Next >" on an order card. */
    public void advanceOrder(int orderId) {
        Order order = orderService.advanceOrder(orderId);
        if (order == null) return;

        if (order.getStatus() == OrderStatus.COMPLETED) {
            revenueTracker.recordCompletedOrder(order);
        }

        app.moveOrderCard(order);
        app.refreshStats(revenueTracker);
        app.addActivityEntry(order.getStatus().getIcon()
                + " Order #" + orderId + " -> "
                + order.getStatus().getDisplayName());
    }

    // ------------------------------------------------------------------
    // Accessors for testing
    // ------------------------------------------------------------------

    public OrderService getOrderService() {
        return orderService;
    }

    public RevenueTracker getRevenueTracker() {
        return revenueTracker;
    }

    public List<MenuItem> getCurrentItems() {
        return Collections.unmodifiableList(currentItems);
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private List<String> formatCurrentItems() {
        Map<MenuItem, Long> counts = currentItems.stream()
                .collect(Collectors.groupingBy(i -> i, LinkedHashMap::new, Collectors.counting()));
        return counts.entrySet().stream()
                .map(e -> {
                    MenuItem mi = e.getKey();
                    long qty = e.getValue();
                    String line = mi.getIcon() + " " + mi.getDisplayName();
                    if (qty > 1) line += " x" + qty;
                    line += "  $" + String.format("%.2f", mi.getPrice() * qty);
                    return line;
                })
                .collect(Collectors.toList());
    }

    private double currentTotal() {
        return currentItems.stream().mapToDouble(item -> item.getPrice()).sum();
    }
}
