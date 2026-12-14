# Object Design Document
## Online Movie Theater Booking System

This document covers the classes we implemented, why we designed them the way we did, how the objects relate to each other and to the GUI, and what we get out of the design.

UML diagram: https://www.figma.com/design/lixaWGoKxyLVvnMEsTu9fN/cs611-final-UML?node-id=0-1&p=f&t=Ps8rbOlMoVsxMvRI-0

---

## 1. Overview

The app is split into three layers. Each layer only talks to the one below it.

```
+--------------------------------------------------------------+
|  GUI  (src/GUI)                                              |
|  MainFrame, MyBookingsPanel, SeatSelectionDialog,            |
|  FoodOrderDialog, SignInDialog, Theme, Main                  |
+-------------------------------+------------------------------+
                                | every change goes through
                                v
+--------------------------------------------------------------+
|  BookingSystem  (FACADE + OBSERVER subject)                  |
|  search, booking, cancelling, food, customers, membership    |
+------+-----------------------+---------------------+---------+
       |                       |                     |
       v                       v                     v
 Database                TheaterSystem          DataLoader
 Movie, Showing,         theater / seating /    reads and writes
 DoubleShowing,          food                   data/*.txt
 Ticket, FoodOrder,
 Customer, Membership
```

- **GUI** builds the windows and reacts to clicks. It holds no business rules of its own.
- **BookingSystem** is the one entry point for every action. It checks the rules, updates the objects, saves to disk and tells the GUI something changed.
- **TheaterSystem** models the physical manifestations of the real world items as a part of the theater experience.
- **DataLoader** is the only class that touches `data/`.

---

## 2. Classes and Object Model

### `BookingSystem` package

| Class | What it does |
|---|---|
| `BookingSystem` | FACADE the GUI talks to. Owns every list (theaters, movies, showings, customers, tickets, food orders, menu). Searches movies, books and cancels tickets, places food orders, registers customers and upgrades memberships. Also the OBSERVER subject: it fires an event after each change. |
| `BookingListener` | OBSERVER interface with one default (do-nothing) method per event: `ticketBooked`, `ticketCancelled`, `foodOrdered`, `customerCreated`, `membershipChanged`. A listener only overrides what it cares about. |
| `DataLoader` | Reads the comma-separated files in `data/` into objects and writes them back. Skips a bad line with a warning instead of crashing. Writes to a temp file and then moves it into place, so a crash mid-save can't leave a half-written file. Package-private, so only `BookingSystem` can use it. |
| `Movie` | Title, genre, runtime and release date. Immutable. |
| `Showing` | One or more movies at a theater at a set start time. Tracks which seats are booked (and how many general-admission tickets are sold) **for this showing**. Works out its end time from the movies' runtimes. |
| `DoubleShowing` | A `Showing` with two movies back to back, used by outdoor and drive-in theaters. |
| `Ticket` | A customer's booking: customer, showing, seat (or `null` for general admission), price paid and booking time. Immutable. |
| `FoodOrder` | Items and quantities ordered with a ticket, plus the service fee and the membership discount at the time of ordering. Works out its own subtotal and total. Immutable. |

### `BookingSystem.customer` package

| Class | What it does |
|---|---|
| `Customer` | Id, name and current `Membership`. The membership can be swapped (upgrade) while the customer keeps its id and tickets. |
| `Membership` | STRATEGY interface: `getName()`, `getDiscount()`, `canBookLuxury()`. |
| `BasicMembership` | Default tier: no discount, no luxury seats. |
| `PreferredMembership` | Paid tier: 10% off tickets and food, can book luxury seats. |
| `MembershipFactory` | FACTORY that turns a saved name (`Basic`, `Preferred`) back into a `Membership`. |

### `TheaterSystem.theater`

| Class | What it does |
|---|---|
| `Theater` | Abstract base: id, name, city. Each subclass says its type, what can be reserved, how food is served and (optionally) its capacity. |
| `IndoorTheater` | Builds a grid of seats from rows x seats per row. The front quarter of rows are Luxury, the next quarter Enhanced, the rest Basic. Uses a concession stand. |
| `OutdoorTheater` | General admission up to a set capacity, nothing to reserve. Uses food delivery with a delivery fee. Shows double features. |
| `DriveInTheater` | A numbered list of parking spots. Uses a concession stand. Shows double features. |
| `DoubleFeature` | Marker interface for theaters that always show two movies. `DataLoader` uses it to reject a showing with the wrong number of movies. |
| `TheaterFactory` | FACTORY that builds the right `Theater` subclass from the type name and parameters in `Theaters.txt`. |

### `TheaterSystem.seating`

| Class | What it does |
|---|---|
| `Reservable` | Interface for anything a customer can reserve: id, price, category, description, facilities, and whether it needs a Preferred membership. |
| `Seat` | Abstract base for indoor seats. Holds the seat id (`A3`) and leaves price, category and facilities to subclasses. |
| `BasicSeat` / `EnhancedSeat` / `LuxurySeat` | The three seat tiers, each with its own price and facilities. `LuxurySeat` overrides `requiresPreferred()` to return `true`. |
| `Parking` | A drive-in parking spot (`P12`). Implements `Reservable` directly since it isn't a seat. |

### `TheaterSystem.food`

| Class | What it does |
|---|---|
| `FoodService` | STRATEGY interface: describe the service, give the menu, give the service fee (0 by default). |
| `ConcessionStand` | Order at the counter, no fee. Used by indoor and drive-in theaters. |
| `FoodDelivery` | Delivered to your spot, with a flat delivery fee. Used by outdoor theaters. |
| `MenuItem` | Name, category (`food` or `drink`) and price. |

### `GUI`

| Class | What it does |
|---|---|
| `Main` | Entry point. Installs the theme, creates **one** `BookingSystem` and opens one or more `MainFrame`s that share it. |
| `MainFrame` | Main window: account bar plus the Movies, My Bookings and Concessions tabs. The Movies tab has the search filters, movie list and showings table. |
| `MyBookingsPanel` | The signed-in customer's current bookings, grouped by showing, with their food orders. Has the Upgrade, Order Food and Cancel buttons. Listens to `BookingSystem` so it stays up to date. |
| `SeatSelectionDialog` | Draws the seat or parking grid for a showing, colored by category. Taken seats and seats the customer's membership can't book are disabled. Shows a live total with the discount. |
| `FoodOrderDialog` | One spinner per menu item for a booking, a live total (discount plus any delivery fee), and Place Order. |
| `SignInDialog` | Sign in by name or register a new customer. |
| `Theme` | FlatLaf look and feel and the shared colors and button/card styles. |

---

## 3. Key design choices

We sought to implement the semester's teaching of different design patterns, listed below.

| Pattern | Where | Why |
|---|---|---|
| **Facade** | `BookingSystem` | The GUI calls one object for everything. It never needs to know how seats are marked, how prices are discounted or how files are saved. |
| **Observer** | `BookingSystem` + `BookingListener`, implemented by `MyBookingsPanel` and `MainFrame` | When something changes (from any window), every interested panel refreshes itself. No panel needs a reference to another panel. |
| **Strategy** | `Membership` (`Basic` / `Preferred`) | Pricing and seat rules change with the tier. Upgrading is just swapping the strategy object on the customer. |
| **Strategy** | `FoodService` (`ConcessionStand` / `FoodDelivery`) | Each theater picks how food is served. `BookingSystem.orderFood` works the same way for both and just asks the service for its menu and fee. |
| **Factory** | `TheaterFactory`, `MembershipFactory` | Turns text from the data files into the right subclass. Adding a new type means one new `case`, and the loader doesn't change. |
| **Inheritance + polymorphism** | `Theater` and its subclasses, `Seat` and its subclasses, `Reservable` | The GUI asks any theater for `getTheaterType()`, `getReservables()` and `getFoodService()`, and asks any reservable for its price, category and facilities, without checking which class it is. |

Additionally, we made some other design choices as a part of the system:

(1) **`Reservable` covers both seats and parking.** Seats and parking spots are different things, so `Parking` doesn't extend `Seat`. But both implement `Reservable`, so tickets, the booking code and the seat grid treat them the same way.

(2) **A `null` seat means general admission.** Outdoor theaters have nothing to reserve, so their `getReservables()` is empty and their tickets carry no seat. `Showing` counts general-admission tickets against the theater's capacity instead.

(3) **Records are immutable and keep what was paid.** `Ticket`, `FoodOrder`, `Movie` and `MenuItem` have only `final` fields. A ticket stores the price paid and a food order stores the discount used, so upgrading later doesn't rewrite old receipts.

(4) **Only `BookingSystem` can change state.** `Showing.markBooked` and the other mutators are package-private, and `DataLoader` is package-private. The GUI can read model objects to display them, but it can't book a seat without going through `BookingSystem`, so the rules always get checked.

(5) **Every change is saved right away and rolled back if saving fails.** Each action updates memory, saves the file, and undoes the memory change if the save throws. Listeners are only fired after a successful save. This keeps what's on screen, what's in memory and what's on disk in sync.

---

## 4. Object and GUI relationship

The GUI **reads** model objects to display them, and **asks `BookingSystem`** to do anything. It never changes a model object directly.

| GUI class | Calls on `BookingSystem` | Listens for |
|---|---|---|
| `SignInDialog` | `findCustomer`, `createCustomer` | - |
| `MainFrame` (Movies tab) | `getGenres`, `getCities`, `getUpcomingNights`, `search`, `getMoviesPlaying`, `getShowings`, `book(customer, showing)` for general admission, `quoteGeneralAdmission` | `membershipChanged` (updates the account bar) |
| `MainFrame` (Concessions tab) | `getMenu` | - |
| `SeatSelectionDialog` | `quotePrice`, `book(customer, showing, seat)`, `cancelTicket` (to undo a partial booking) | - |
| `MyBookingsPanel` | `getCurrentTickets`, `getFoodOrders`, `isPreferred`, `upgradeToPreferred`, `cancelTicket` | `ticketBooked`, `ticketCancelled`, `foodOrdered`, `membershipChanged` |
| `FoodOrderDialog` | `getFoodService`, `quoteFood`, `orderFood` | - |

A typical flow, booking seats:

1. The user picks a showing in `MainFrame` and clicks **Book Showing...**
2. `MainFrame` checks `theater.getReservables()`. If it's empty (outdoor), it books general admission. Otherwise it opens `SeatSelectionDialog`.
3. The dialog draws one button per `Reservable`. It asks the `Showing` which are taken and the customer's `Membership` which are allowed, and calls `quotePrice` for the live total.
4. On **Book Selected**, it calls `BookingSystem.book` for each seat. If any one fails, it cancels the ones that already went through, so the booking is all or nothing.
5. `BookingSystem` marks the seat on the `Showing`, creates the `Ticket`, saves `Tickets.txt` and fires `ticketBooked`.
6. Every open `MyBookingsPanel` gets `ticketBooked` and refreshes its table.

---

## 5. Benefits of the design

- **Easy to extend.** A new theater type is a new `Theater` subclass plus one `case` in `TheaterFactory`. A new seat tier is a new `Seat` subclass. A new membership tier is a new `Membership` class plus one `case` in `MembershipFactory`. The GUI already works through the base types, so it needs little or no change.
- **GUI and logic are separate.** All the rules (luxury seats need Preferred, can't book a started showing, discounts, delivery fees, sold out) live in `BookingSystem` and the model classes. The GUI could be swapped for a different front end without touching them, and the rules can be tested without opening a window.
- **Consistent state.** One `BookingSystem` per run, one place that changes state, save-then-notify with rollback on failure. Windows can't drift out of sync with each other or with the files.
- **Reusable objects.** Seats, parking spots and food services are built once per theater and shared by every showing. Per-showing state stays on `Showing`.
- **Readable.** Each class has one job, and the packages (`theater`, `seating`, `food`, `customer`, `GUI`) mirror the parts of a real movie theater, so it's easy to find where something lives.
