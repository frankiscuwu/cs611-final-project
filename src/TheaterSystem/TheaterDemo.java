package TheaterSystem;

import java.util.List;

/** Quick test of the theater classes using a tiny hard-coded menu. */
public class TheaterDemo {
    public static void main(String[] args) {
        List<MenuItem> menu = List.of(
                new MenuItem("Small Popcorn", "food", 6.50),
                new MenuItem("Small Soda", "drink", 5.00));

        Theater[] theaters = {
            new IndoorTheater(1, "Boston Cinema", "Boston", 8, 10, menu),
            new DriveInTheater(2, "Starlight Drive-In", "Boston", 25, menu),
            new OutdoorTheater(3, "Common Lawn Movies", "Boston", 3.50, menu)
        };

        // Polymorphism: same loop, different behaviour per theater type
        for (Theater t : theaters) {
            System.out.println(t);
            System.out.println("  Food: " + t.getFoodService().describeService());
            System.out.println("  Menu: " + t.getFoodService().getMenu());
            System.out.println("  Reservable items: " + t.getReservables().size());
            if (t instanceof DoubleFeature) {
                System.out.println("  " + ((DoubleFeature) t).describeDoubleFeature());
            }
        }

        // Seat categories in the indoor theater
        IndoorTheater indoor = (IndoorTheater) theaters[0];
        int luxury = 0, enhanced = 0, basic = 0;
        for (Seat s : indoor.getSeats()) {
            switch (s.getCategory()) {
                case "Luxury" -> luxury++;
                case "Enhanced" -> enhanced++;
                default -> basic++;
            }
        }
        System.out.println("\nIndoor seats -> luxury: " + luxury
                + ", enhanced: " + enhanced + ", basic: " + basic);

        // Reservation logic
        Seat first = indoor.getSeats().get(0);
        System.out.println("\n" + first);
        System.out.println("Facilities: " + first.getFacilities());
        System.out.println("Reserve once:  " + first.reserve());
        System.out.println("Reserve again: " + first.reserve() + " (should be false)");
        System.out.println(first);
        System.out.println("Available seats: " + indoor.getAvailableReservables().size() + " of 80");
        first.release();
        System.out.println("After release:  " + first);

        DriveInTheater driveIn = (DriveInTheater) theaters[1];
        Parking spot = driveIn.getParkingSpots().get(0);
        spot.reserve();
        System.out.println("\n" + spot);
        System.out.println("Drive-in available spots: " + driveIn.getAvailableReservables().size() + " of 25");
    }
}
