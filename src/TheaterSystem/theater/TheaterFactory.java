package TheaterSystem.theater;

import TheaterSystem.food.MenuItem;

import java.util.List;

/** FACTORY: builds the right Theater subclass from its type name. */
public final class TheaterFactory {
    private TheaterFactory() {
    }

    /**
     * @param params type-specific values, as text:
     *               indoor: rows, seatsPerRow
     *               outdoor: capacity, deliveryFee
     *               drive-in: spots
     * @throws IllegalArgumentException for an unknown type or bad/missing params
     */
    public static Theater create(int id, String type, String name, String city,
            List<String> params, List<MenuItem> menu) {
        switch (type.trim().toLowerCase()) {
            case "indoor":
                require(params, 2, "indoor", "rows, seatsPerRow");
                return new IndoorTheater(id, name, city,
                        Integer.parseInt(params.get(0)), Integer.parseInt(params.get(1)), menu);
            case "outdoor":
                require(params, 2, "outdoor", "capacity, deliveryFee");
                return new OutdoorTheater(id, name, city,
                        Integer.parseInt(params.get(0)), Double.parseDouble(params.get(1)), menu);
            case "drive-in":
            case "drive-ins":
                require(params, 1, "drive-in", "spots");
                return new DriveInTheater(id, name, city, Integer.parseInt(params.get(0)), menu);
            default:
                throw new IllegalArgumentException("unknown theater type '" + type + "'");
        }
    }

    private static void require(List<String> params, int n, String type, String expected) {
        if (params.size() < n) {
            throw new IllegalArgumentException(type + " theaters need: " + expected);
        }
    }
}
