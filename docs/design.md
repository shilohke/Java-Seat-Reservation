# Design – Seat Reservation System

## 1. Purpose

A Java Swing program for a small theater with 30 seats (5 rows × 6 seats). Staff can view seats, reserve a seat, cancel a reservation, search, and see a summary. Reservations are saved to a file and loaded again when the program starts.

## 2. Seat Information

Each seat stores:

| Field | Type | Meaning |
|---|---|---|
| `seatNumber` | String | Row + letter, such as `2C` |
| `category` | String | Premium, Standard, or Economy |
| `price` | double | Ticket price |
| `reserved` | boolean | true if someone has the seat |
| `customerName` | String | Empty when the seat is available |

| Rows | Category | Price |
|---|---|---|
| 1–2 | Premium | $25.00 |
| 3–4 | Standard | $18.00 |
| 5 | Economy | $12.00 |

## 3. Classes

| Class | Job |
|---|---|
| `Seat` | Holds one seat's data. `reserve()` and `cancel()` check the rules and change the status. |
| `ReservationFrame` | Extends `JFrame` (inheritance). Builds the window, handles button clicks, and contains the reservation, search, summary, and file logic. |
| `Main` | Starts the program. |

No `PremiumSeat` or `EconomySeat` subclasses are used. The category is just data stored in `Seat`.

## 4. How Seats Are Stored

- A `Seat[5][6]` array matches the theater layout. Loops over it build the buttons and calculate the summary.
- A `HashMap<String, Seat>` finds a seat quickly from text like `3D`.
- An `ArrayList<Seat>` holds search results.

The array and the map point to the same `Seat` objects, so a change shows up in both.

## 5. GUI Components

```
+--------------------------------------------------+
|                    S C R E E N                   |
+----------------------------------+---------------+
| [1A][1B][1C][1D][1E][1F]         | Seat number   |
| [2A][2B][2C][2D][2E][2F]         | [Reserve]     |
| [3A][3B][3C][3D][3E][3F]         | [Cancel]      |
| [4A][4B][4C][4D][4E][4F]         | Search box    |
| [5A][5B][5C][5D][5E][5F]         | [Search]      |
| green = available, red = reserved| Summary text  |
|                                  | [Show Summary]|
+----------------------------------+---------------+
|        Legend and category prices                |
+--------------------------------------------------+
```

- `JFrame` with `BorderLayout`
- 30 `JButton`s in a `GridLayout` (green = available, red = reserved)
- `JTextField` for the seat number and for the search text
- `JButton`s: Reserve, Cancel, Search, Show Summary
- `JTextArea` showing the live summary
- `JOptionPane` dialogs for the name prompt, confirmations, search results, and errors

## 6. Reserve Workflow

1. Enter a seat number (or click a seat) and press **Reserve**.
2. If the seat does not exist, show an error.
3. If the seat is already reserved, show an error with the customer's name.
4. Ask for the customer's name (the prompt shows category and price).
5. If the user closes the prompt, stop. If the name is empty, show an error.
6. Update the `Seat` object, refresh the GUI, and save the file.
7. Show a confirmation with the seat, category, and price.

## 7. Cancel Workflow

1. Enter a seat number and press **Cancel**.
2. If the seat does not exist or is not reserved, show an error.
3. Ask the user to confirm.
4. Clear the customer name and mark the seat available.
5. Refresh the GUI and save the file.

## 8. Search

The user types a seat number or a name.
- **Seat number:** exact match, ignoring upper/lower case. Works for available seats too.
- **Name:** partial match, ignoring case. Only reserved seats can match.
- Every match shows seat, customer, category, price, and status.
- If nothing matches, a "no match" message is shown.

## 9. File Storage

File: `data/reservations.txt`. One line per reserved seat, fields separated by `|`:

```
# seatNumber|customerName|category|price
2C|Alex Kim|Premium|25.00
```

- Blank lines and lines starting with `#` are ignored.
- Available seats are not written.
- The file is loaded when the program starts and saved after every reserve and cancel.
- Saving writes a temporary file first and then replaces the real file, so a failed save does not wipe old data.
- Names cannot contain `|` because it separates the fields.

## 10. Exception Handling

| Problem | What the program does |
|---|---|
| File missing (first run) | Starts with all seats available. No error. |
| File cannot be read (`IOException`) | Shows a message and starts with all seats available. |
| File cannot be saved (`IOException`) | Shows a message. The change is still on screen. |
| Wrong number of fields | Skips that line and shows a warning. |
| Invalid price (`NumberFormatException`) | Skips that line and shows a warning. |
| Unknown seat, or category/price does not match | Skips that line and shows a warning. |
| Empty name or duplicate seat in file | Skips that line and shows a warning. |
| Empty name when reserving | Error message; seat stays available. |

The program shows a message instead of crashing.

## 11. Major Methods

- **Seat:** `reserve()`, `cancel()`, `getStatus()`, `getDetails()`, getters
- **ReservationFrame, seats and logic:** `initializeSeats()`, `categoryForRow()`, `priceForCategory()`, `findSeat()`, `searchSeats()`, `buildSummaryText()`
- **ReservationFrame, GUI:** `buildSeatPanel()`, `buildControlPanel()`, `refreshDisplay()`, `updateSeatButton()`
- **ReservationFrame, events:** `handleSeatClick()`, `handleReserve()`, `handleCancel()`, `handleSearch()`, `showSummaryDialog()`
- **ReservationFrame, files:** `loadSavedReservations()`, `readReservationFile()`, `applyRecord()`, `saveReservations()`
- **Main:** `main()`
