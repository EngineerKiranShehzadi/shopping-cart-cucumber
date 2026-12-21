package shop;

import java.util.HashMap;
import java.util.Map;

public final class Cart {
    private static final Map<String, Integer> PRICES_IN_CENTS = Map.of(
            "Pen", 200, "Notebook", 500, "Backpack", 4000, "Headphones", 6000);
    private final Map<String, Integer> quantities = new HashMap<>();
    private String discountCode = "";

    public void add(String item, int quantity) {
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }
        if (!PRICES_IN_CENTS.containsKey(item)) {
            throw new IllegalArgumentException("Unknown item");
        }
        int current = quantityOf(item);
        if (quantity > 10 - current) {
            throw new IllegalArgumentException("Quantity cannot exceed 10");
        }
        quantities.put(item, current + quantity);
    }

    public int quantityOf(String item) {
        return quantities.getOrDefault(item, 0);
    }

    public void remove(String item) {
        quantities.remove(item);
        if (quantities.isEmpty() || ("SAVE20".equals(discountCode) && subtotal() < 10_000)) {
            discountCode = "";
        }
    }

    public void applyDiscount(String code) {
        if (!"SAVE10".equals(code) && !("SAVE20".equals(code) && subtotal() >= 10_000)) {
            throw new IllegalArgumentException("Invalid code");
        }
        discountCode = code;
    }

    private int subtotal() {
        return quantities.entrySet().stream()
                .mapToInt(line -> PRICES_IN_CENTS.get(line.getKey()) * line.getValue())
                .sum();
    }

    public Summary review() {
        int subtotal = subtotal();
        int percent = switch (discountCode) {
            case "SAVE10" -> 10;
            case "SAVE20" -> 20;
            default -> 0;
        };
        int discounted = subtotal - subtotal * percent / 100;
        int shipping = quantities.isEmpty() || discounted >= 5_000 ? 0 : 500;
        return new Summary(subtotal, discounted, shipping);
    }

    /** All amounts are in cents. */
    public record Summary(int subtotal, int discountedSubtotal, int shipping) {
        public int total() {
            return discountedSubtotal + shipping;
        }
    }
}
