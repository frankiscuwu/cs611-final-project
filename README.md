https://www.figma.com/design/lixaWGoKxyLVvnMEsTu9fN/cs611-final-UML?node-id=0-1&p=f&t=Ps8rbOlMoVsxMvRI-0


Each group will present their final project in lieu of a final exam. A presentation schedule will be created as we get closer.


Project requirements (for both projects)

The main requirement is a strong and robust object model.
A strong and easy to use graphical user interface
The data created should be persistent. In other words, if the system goes down and restarts, the data entered should be saved.
60% Implementation and Demonstration
40% Object Design Documentation

```
javac -cp "lib/*" -d out $(find src -name "*.java")
java -cp "out:lib/*" GUI.Main
```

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


Deliverables:

Read me file
Java source code
Object design document - Documentation of the classes you implemented. Explaining your design choices, object model, object and GUI relationship, benefit of your design.
