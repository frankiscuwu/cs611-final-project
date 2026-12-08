package TheaterSystem.theater;

import TheaterSystem.food.ConcessionStand;
import TheaterSystem.food.FoodService;
import TheaterSystem.food.MenuItem;
import TheaterSystem.seating.BasicSeat;
import TheaterSystem.seating.EnhancedSeat;
import TheaterSystem.seating.LuxurySeat;
import TheaterSystem.seating.Reservable;
import TheaterSystem.seating.Seat;

import java.util.ArrayList;
import java.util.List;

/**
 * Indoor theater with luxury, enhanced and basic seats and a concession
 * stand. Front rows are luxury, then enhanced, the rest basic.
 */
public class IndoorTheater extends Theater {
    private final List<Seat> seats = new ArrayList<>();
    private final FoodService foodService;

    public IndoorTheater(int id, String name, String city, int rows, int seatsPerRow,
                         List<MenuItem> menu) {
        super(id, name, city);
        this.foodService = new ConcessionStand(menu);
        int luxuryRows = Math.max(1, rows / 4);
        int enhancedRows = Math.max(1, rows / 4);

        for (int r = 0; r < rows; r++) {
            char rowLetter = (char) ('A' + r);
            for (int n = 1; n <= seatsPerRow; n++) {
                String seatId = "" + rowLetter + n;
                if (r < luxuryRows) {
                    seats.add(new LuxurySeat(seatId));
                } else if (r < luxuryRows + enhancedRows) {
                    seats.add(new EnhancedSeat(seatId));
                } else {
                    seats.add(new BasicSeat(seatId));
                }
            }
        }
    }

    public List<Seat> getSeats() {
        return new ArrayList<>(seats);
    }

    @Override
    public String getTheaterType() {
        return "Indoor";
    }

    @Override
    public List<Reservable> getReservables() {
        return new ArrayList<Reservable>(seats);
    }

    @Override
    public FoodService getFoodService() {
        return foodService;
    }
}
