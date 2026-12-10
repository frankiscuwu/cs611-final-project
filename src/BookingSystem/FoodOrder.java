package BookingSystem;

import TheaterSystem.food.MenuItem;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Food bought for a ticket's showing. Where it comes from (concession stand
 * or delivery) is decided by the showing's theater; the order just records
 * what was bought and the service fee that theater charged.
 */
public class FoodOrder {
    private final int id;
    private final Ticket ticket;
    private final Map<MenuItem, Integer> items;
    private final double serviceFee;
    private final LocalDateTime orderedAt;

    public FoodOrder(int id, Ticket ticket, Map<MenuItem, Integer> items, double serviceFee,
            LocalDateTime orderedAt) {
        this.id = id;
        this.ticket = ticket;
        this.items = Collections.unmodifiableMap(new LinkedHashMap<>(items));
        this.serviceFee = serviceFee;
        this.orderedAt = orderedAt;
    }

    public int getId() {
        return id;
    }

    public Ticket getTicket() {
        return ticket;
    }

    /** Item -> quantity, in the order they were added. */
    public Map<MenuItem, Integer> getItems() {
        return items;
    }

    public double getServiceFee() {
        return serviceFee;
    }

    public double getSubtotal() {
        double sum = 0;
        for (Map.Entry<MenuItem, Integer> e : items.entrySet()) {
            sum += e.getKey().getPrice() * e.getValue();
        }
        return Math.round(sum * 100) / 100.0;
    }

    public double getTotal() {
        return Math.round((getSubtotal() + serviceFee) * 100) / 100.0;
    }

    public LocalDateTime getOrderedAt() {
        return orderedAt;
    }

    /** e.g. "Order #3: Small Popcorn x2, Soda x1 ($25.50)" */
    @Override
    public String toString() {
        List<String> parts = new ArrayList<>();
        for (Map.Entry<MenuItem, Integer> e : items.entrySet()) {
            parts.add(e.getKey().getName() + " x" + e.getValue());
        }
        return String.format("Order #%d: %s ($%.2f)", id, String.join(", ", parts), getTotal());
    }
}
