# CS611-Final Project
## Online Movie Theater Booking System
- Names: Frank Yang, Ivan Li and Jiya Patel
- Emails: yangfr@bu.edu / ivanli@bu.edu / jiyap@bu.edu
- Student IDs: U33372679 / U01883433 / U18606667

## Files
* `src/GUI/Main.java` - Entry point; installs the theme and opens the main window. Pass a number (e.g. `2`) to open that many windows sharing one booking system, to simulate several customers booking at once.
* `src/GUI/` - The Swing GUI: `MainFrame` (Movies, My Bookings and Concessions tabs), `SignInDialog`, `SeatSelectionDialog`, `FoodOrderDialog`, `MyBookingsPanel`, and `Theme` (FlatLaf look and shared colors).
* `src/BookingSystem/` - `BookingSystem` (FACADE the GUI talks to, and OBSERVER subject), `BookingListener`, `DataLoader` (reads/writes `data/`), and the core records: `Movie`, `Showing`, `DoubleShowing`, `Ticket`, `FoodOrder`.
* `src/BookingSystem/customer/` - `Customer`, the `Membership` STRATEGY (`BasicMembership`, `PreferredMembership`), and `MembershipFactory`.
* `src/TheaterSystem/theater/` - Base `Theater` and its subclasses (`IndoorTheater`, `OutdoorTheater`, `DriveInTheater`), the `DoubleFeature` marker interface, and `TheaterFactory`.
* `src/TheaterSystem/seating/` - The `Reservable` interface, base `Seat` and its subclasses (`LuxurySeat`, `EnhancedSeat`, `BasicSeat`), and `Parking` for drive-ins.
* `src/TheaterSystem/food/` - The `FoodService` STRATEGY (`ConcessionStand`, `FoodDelivery`) and `MenuItem`.
* `data/` - Persistent data files: theaters, movies, showings and the menu (edited by hand), plus customers, tickets and food orders (written by the app).
* UML diagram: https://www.figma.com/design/lixaWGoKxyLVvnMEsTu9fN/cs611-final-UML?node-id=0-1&p=f&t=Ps8rbOlMoVsxMvRI-0

## How to compile
These are standard Java 8 files. From the project root (the folder containing `src/`, `lib/` and `data/`):

```
javac -cp "lib/*" -d out $(find src -name "*.java")
java -cp "out:lib/*" GUI.Main
```

On Windows, use `;` instead of `:` in the classpath (`"out;lib/*"`).

Run from the project root so the app can find `data/`. To open two windows at once, run `java -cp "out:lib/*" GUI.Main 2`.

## Notes

- **Numbers**: Costs, items, data, etc., were all chosen randomly without real world considerations. They might be slightly off.

## Data files

All data lives in `data/`. Each file has one record per line, with fields separated by commas. Lines starting with `//` and blank lines are ignored. A malformed line is skipped with a warning instead of stopping the app.

**Edited by hand** (read at startup):

| File | Fields |
|---|---|
| `Food_and_Drinks.txt` | name, type (`food` \| `drink`), price |
| `Theaters.txt` | name, type, city, then by type: `indoor`: rows, seatsPerRow · `outdoor`: capacity, deliveryFee · `drive-in`: spots |
| `Movies.txt` | title, genre, runtime (min), release date (`yyyy-MM-dd`, optional) |
| `Showings.txt` | id, theater name, start (`yyyy-MM-dd HH:mm`), movie[, second movie for double features] |

**Written by the app** (read at startup, saved after every change):

| File | Fields |
|---|---|
| `Customers.txt` | id, name, membership (`Basic` \| `Preferred`) |
| `Tickets.txt` | id, customerId, showingId, seatId (blank = general admission), pricePaid, bookedAt (ISO) |
| `FoodOrders.txt` | id, ticketId, items (`name x qty; ...`), serviceFee, orderedAt (ISO), discount (optional, e.g. `0.1`) |

Showing ids must not change once tickets exist, because `Tickets.txt` refers to them.

## Input/Output Example
A short session: sign in, book two seats, order food, then upgrade to Preferred. (This is a GUI, so "Input" is a click or typed text and "Output" is what the window shows.)

```
Output: [Sign In popup]
  Welcome to the Online Booking System
  Sign in with your name, or register as a new customer.
  Name: [__________]
  [Sign In]  [Register]

Input: type "Frank Yang", click Sign In

Output: [Main window, Movies tab]   Signed in as Frank Yang (Basic)  [Sign Out]
  Search: [______]  Genre: [All genres]  Released: [yyyy-mm-dd]
  City: [All cities]  Night: [Any night]
  +-----------------------------+-------------------------------------------+
  | Avengers: Doomsday          | Select a movie                            |
  | Avengers: Endgame           |                                           |
  | ...                         |                                           |
  +-----------------------------+-------------------------------------------+

Input: type "avengers" in Search, pick "Boston" for City, click "Avengers: Endgame"

Output:
  Avengers: Endgame  —  Action, 181 min, released Apr 26, 2019
  Theater     | City   | Type   | Date              | Time               | Double Feature | Food
  AMC BOSTON  | Boston | Indoor | Wed, Dec 16, 2026 | 8:45 PM - 11:46 PM |                | Concession stand: order at the counter
  ...
                              [Book Showing...]

Input: select the AMC BOSTON row, click Book Showing...

Output: [Seat selection popup]
  AMC BOSTON  |  Wed, Dec 16, 2026  |  8:45 PM - 11:46 PM
                    [ SCREEN ]
  A1 A2 ... A10     <- Luxury, grayed out (Preferred members only)
  B1 B2 ... B10
  C1 C2 ... C10     <- Enhanced
  D1 D2 ... D10
  E1 E2 ... E10     <- Basic
  ...
  H1 H2 ... H10
  Basic $12.00  Enhanced $18.00  Luxury $25.00  Selected  Taken  Preferred members only
  Total: $0.00
                  [Book Selected]

Input: click F4 and F5, click Book Selected

Output:
  Booked F4, F5 for Frank Yang!
  Total: $24.00

Input: open the My Bookings tab, select the Avengers: Endgame booking, click Order Food...

Output: [Order Food popup]
  AMC BOSTON - Concession stand: order at the counter
  Small Popcorn    $6.50   [0]
  Medium Popcorn   $8.00   [0]
  ...
  Total: $0.00   [Place Order]

Input: set Small Popcorn to 2, click Place Order

Output:
  Order #1: Small Popcorn x2 ($13.00)

Input: click Upgrade to Preferred..., then Yes

Output:
  Upgrade Frank Yang to Preferred for $30.00?
  10% off tickets and food, plus access to Luxury seats.
  ...
  Frank Yang is now a Preferred member!
  Charged: $30.00

Input: close the window

Output: (the app exits; the tickets, food order and new membership are saved in data/)
```
