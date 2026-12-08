package TheaterSystem;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * Loads the team's real data files and prints what was built.
 * Usage: java TheaterSystem.TheaterLoaderDemo [dataFolder]   (default: data)
 */
public class TheaterLoaderDemo {
    public static void main(String[] args) throws Exception {
        Path dataDir = Paths.get(args.length > 0 ? args[0] : "data");

        List<MenuItem> menu = TheaterLoader.loadMenu(dataDir.resolve("Food_and_Drinks.txt"));
        List<Theater> theaters = TheaterLoader.loadTheaters(dataDir.resolve("Theaters.txt"), menu);

        System.out.println("Loaded " + menu.size() + " menu items and "
                + theaters.size() + " theaters\n");

        int indoor = 0, outdoor = 0, driveIn = 0;
        for (Theater t : theaters) {
            System.out.println(t + " | " + t.getFoodService().describeService()
                    + " | reservable: " + t.getReservables().size()
                    + (t instanceof DoubleFeature ? " | double feature" : ""));
            if (t instanceof IndoorTheater) indoor++;
            else if (t instanceof OutdoorTheater) outdoor++;
            else if (t instanceof DriveInTheater) driveIn++;
        }
        System.out.println("\nindoor: " + indoor + ", outdoor: " + outdoor + ", drive-in: " + driveIn);
        System.out.println("First menu item: " + menu.get(0));
    }
}
