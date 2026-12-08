package TheaterSystem;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads the team's data files and builds theater objects from them.
 * This is what makes the theater data persistent: edit the .txt files
 * and the system picks the changes up the next time it starts.
 *
 * Line format: comma-separated, blank lines and lines starting with //
 * are ignored. Bad lines are reported and skipped, not fatal.
 */
public class TheaterLoader {
    // Theaters.txt has no size columns, so these defaults are used.
    // City is optional (third column); DEFAULT_CITY is used when it is missing.
    public static final String DEFAULT_CITY = "Boston";
    public static final int INDOOR_ROWS = 8;
    public static final int INDOOR_SEATS_PER_ROW = 10;
    public static final int DRIVE_IN_SPOTS = 25;
    public static final double DELIVERY_FEE = 3.50;

    /** Food_and_Drinks.txt: name, food|drink, price */
    public static List<MenuItem> loadMenu(Path file) throws IOException {
        List<MenuItem> menu = new ArrayList<>();
        int lineNo = 0;
        for (String raw : Files.readAllLines(file)) {
            lineNo++;
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("//")) {
                continue;
            }
            String[] parts = line.split(",");
            if (parts.length != 3) {
                warn(file, lineNo, "expected 3 fields: " + line);
                continue;
            }
            try {
                double price = Double.parseDouble(parts[2].trim());
                menu.add(new MenuItem(parts[0].trim(), parts[1].trim().toLowerCase(), price));
            } catch (NumberFormatException e) {
                warn(file, lineNo, "bad price: " + line);
            }
        }
        return menu;
    }

    /** Theaters.txt: name, indoor|outdoor|drive-in[, city] */
    public static List<Theater> loadTheaters(Path file, List<MenuItem> menu) throws IOException {
        List<Theater> theaters = new ArrayList<>();
        int lineNo = 0;
        int nextId = 1;
        for (String raw : Files.readAllLines(file)) {
            lineNo++;
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("//")) {
                continue;
            }
            String[] parts = line.split(",");
            if (parts.length < 2 || parts.length > 3) {
                warn(file, lineNo, "expected 2 or 3 fields: " + line);
                continue;
            }
            String name = parts[0].trim();
            String type = parts[1].trim().toLowerCase();
            String city = parts.length == 3 ? parts[2].trim() : DEFAULT_CITY;

            // One place decides which class a type string becomes
            switch (type) {
                case "indoor":
                    theaters.add(new IndoorTheater(nextId++, name, city,
                            INDOOR_ROWS, INDOOR_SEATS_PER_ROW, menu));
                    break;
                case "outdoor":
                    theaters.add(new OutdoorTheater(nextId++, name, city, DELIVERY_FEE, menu));
                    break;
                case "drive-ins":
                case "drive-in":
                    theaters.add(new DriveInTheater(nextId++, name, city, DRIVE_IN_SPOTS, menu));
                    break;
                default:
                    warn(file, lineNo, "unknown theater type '" + type + "'");
            }
        }
        return theaters;
    }

    private static void warn(Path file, int lineNo, String message) {
        System.err.println("Skipping " + file.getFileName() + " line " + lineNo + ": " + message);
    }
}
