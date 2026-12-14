# Pseudocode – Theater Seat Reservation System

## 1. Initialize All 30 Seats

```
make an empty 5 x 6 grid and an empty lookup table

for each row number 1 to 5
    for each column 1 to 6
        letter = A for column 1, B for column 2, ... F for column 6
        number = row number followed by letter       (example: 3D)
        category = GET CATEGORY(row number)
        price = GET PRICE(category)
        make a seat with number, category, price (available, no customer)
        put the seat in the grid and in the lookup table under its number
```

## 2. Assign Category and Price

```
GET CATEGORY(row number)
    if row is 1 or 2: return Premium
    if row is 3 or 4: return Standard
    otherwise: return Economy

GET PRICE(category)
    if Premium: return 25.00
    if Standard: return 18.00
    otherwise: return 12.00
```

## 3. Start the Program and Load Reservations

```
create the window (this creates all seats, section 1)
LOAD RESERVATIONS
REFRESH DISPLAY
show the window
```

```
LOAD RESERVATIONS
    try
        if the file does not exist
            leave every seat available and stop      (first run, not an error)

        open the file
        make an empty list of warnings
        line number = 0
        while there is another line
            add 1 to line number
            remove spaces from the line
            if the line is empty or starts with "#": skip it
            try to PROCESS RECORD(line)
            if it reports a problem: add "Line <number> skipped: <reason>" to warnings
        close the file

        if there are warnings: show them all in one message
    if the file cannot be read
        make every seat available again
        show "could not read file, starting with all seats available"
```

## 4. Handle File and Data Errors

```
PROCESS RECORD(line)
    split the line at each "|"
    if there are not exactly 4 parts: report "wrong number of fields"

    seat number, customer, category, price text = the 4 parts

    seat = FIND SEAT(seat number)
    if no such seat: report "unknown seat"

    try to turn the price text into a number
    if that fails: report "invalid price"

    if category is not the seat's category: report "category mismatch"
    if price is not the seat's price: report "price mismatch"

    reserve the seat for the customer
    (reserving reports a problem if the name is empty or the seat is already taken)
```

"Report" means stop this line and send the reason back. The loader saves it as a warning and goes on to the next line.

## 5. Display / Refresh the GUI

```
REFRESH DISPLAY
    for each seat in the grid
        if the seat is reserved
            make its button red, text "number + Reserved"
            tooltip = customer, category, price
        otherwise
            make its button green, text "number + Available"
            tooltip = category, price
    set the summary text area to CALCULATE SUMMARY
```

## 6. Reserve a Seat

```
when Reserve is pressed
    seat = FIND SEAT(text in the seat box)

    if no such seat: show error and stop
    if seat is reserved: show error "already reserved by <customer>" and stop

    name = ask the user for a customer name (show seat, category, price)
    if the user closed the prompt: stop

    if name is empty after removing spaces: show error and stop
    if name contains "|": show error and stop

    mark the seat reserved and store the name
    REFRESH DISPLAY
    SAVE RESERVATIONS
    show confirmation with seat, customer, category, price
```

## 7. Cancel a Reservation

```
when Cancel is pressed
    seat = FIND SEAT(text in the seat box)

    if no such seat: show error and stop
    if seat is not reserved: show error "nothing to cancel" and stop

    ask the user to confirm
    if the answer is no: stop

    clear the customer name and mark the seat available
    REFRESH DISPLAY
    SAVE RESERVATIONS
    show confirmation
```

## 8. Search

```
when Search is pressed (or Enter in the search box)
    query = search text without spaces, in lower case
    if query is empty: show error and stop

    matches = empty list
    for each seat
        number matches = the seat number (lower case) equals the query
        name matches   = the seat is reserved and its customer name
                         (lower case) contains the query
        if number matches or name matches: add the seat to matches

    if matches is empty
        show "No seat or reservation matches <query>"
    otherwise
        for each match show seat, customer, category, price, status
```

## 9. Calculate the Summary

```
CALCULATE SUMMARY
    total = 0, reserved = 0, revenue = 0
    premium = 0, standard = 0, economy = 0

    for each seat
        add 1 to total
        if the seat is reserved
            add 1 to reserved
            add the seat's price to revenue
            add 1 to premium, standard, or economy by the seat's category

    available = total - reserved
    show total, reserved, available, revenue, premium, standard, economy
```

All numbers come from looping over the current seats. Nothing is typed in by hand.

## 10. Save Reservations

```
SAVE RESERVATIONS
    try
        if the data folder does not exist: create it
        open a temporary file
        write the header line
        for each seat
            if the seat is reserved
                write one line: number | customer | category | price (2 decimals)
        close the temporary file
        replace the real file with the temporary file
    if writing fails
        show "change was made but could not be saved" and the reason
```

## 11. Find Seat

```
FIND SEAT(text)
    if text is nothing: return nothing
    clean = text without spaces, in upper case
    return the seat with that number from the lookup table, or nothing if none
```
