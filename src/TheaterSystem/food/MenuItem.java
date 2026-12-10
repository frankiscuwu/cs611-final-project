package TheaterSystem.food;

/** One item on a food menu: name, category ("food" or "drink") and price. */
public class MenuItem {
    private final String name;
    private final String category;
    private final double price;

    public MenuItem(String name, String category, double price) {
        this.name = name;
        this.category = category;
        this.price = price;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public double getPrice() {
        return price;
    }

    @Override
    public String toString() {
        return String.format("%s (%s) $%.2f", name, category, price);
    }
}
