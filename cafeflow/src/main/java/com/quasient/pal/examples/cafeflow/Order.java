package com.quasient.pal.examples.cafeflow;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * A cafe order: a collection of menu items progressing through the pipeline.
 *
 * <p>Orders are created by {@link OrderService} and advanced through
 * {@link OrderStatus} stages. The {@link #getSummary()} provides a compact
 * human-readable description shown on order cards.
 */
public class Order {

    private final int id;
    private final List<MenuItem> items;
    private final double total;
    private final String summary;
    private OrderStatus status;

    public Order(int id, List<MenuItem> items) {
        this.id = id;
        this.items = Collections.unmodifiableList(new ArrayList<>(items));
        this.status = OrderStatus.NEW;
        this.total = items.stream().mapToDouble(item -> item.getPrice()).sum();
        this.summary = buildSummary();
    }

    /**
     * Advances this order to the next pipeline stage.
     *
     * @return {@code true} if the order advanced; {@code false} if already completed
     */
    public boolean advance() {
        OrderStatus next = status.next();
        if (next == null) return false;
        status = next;
        return true;
    }

    public int getId()             { return id; }
    public List<MenuItem> getItems() { return items; }
    public double getTotal()       { return total; }
    public String getSummary()     { return summary; }
    public OrderStatus getStatus() { return status; }

    private String buildSummary() {
        Map<MenuItem, Long> counts = items.stream()
                .collect(Collectors.groupingBy(
                        i -> i, LinkedHashMap::new, Collectors.counting()));
        return counts.entrySet().stream()
                .map(e -> {
                    String name = e.getKey().getDisplayName();
                    return e.getValue() > 1 ? e.getValue() + "x" + name : name;
                })
                .collect(Collectors.joining(", "));
    }
}
