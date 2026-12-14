# Test Plan – Seat Reservation System

Run the tests in order from the project root. Before you start, `data/reservations.txt` should contain only the `#` comment line(s). Fill in **Actual Result** and **Pass/Fail** as you run each test.

Tester: ______________  Date: ______________

## Required Tests

| # | Test | Action / Input | Expected Result | Actual Result | Pass/Fail |
|---|---|---|---|---|---|
| 1 | Reserve a Premium seat | Enter `2C`, press Reserve, enter name `Alex` | Prompt shows Premium and $25.00. Seat 2C turns red. Confirmation shows Alex, Premium, $25.00. Summary: reserved 1, revenue $25.00. | | |
| 2 | Reserve a Standard seat | Enter `3D`, reserve for `Maria` | Seat 3D turns red. Confirmation shows Standard, $18.00. Revenue $43.00. | | |
| 3 | Reserve an Economy seat | Enter `5A`, reserve for `Sam` | Seat 5A turns red. Confirmation shows Economy, $12.00. Revenue $55.00. | | |
| 4 | Reserve an already reserved seat | Enter `2C`, press Reserve | Error says seat 2C is already reserved by Alex. No name prompt. Nothing changes. | | |
| 5 | Cancel a reservation | Enter `3D`, press Cancel, choose Yes | Seat 3D turns green. Summary: reserved 2, revenue $37.00. | | |
| 6 | Cancel an available seat | Enter `1A`, press Cancel | Error says seat 1A is not reserved. Nothing changes. | | |
| 7 | Search – found | Search `alex` (then `2C`) | Shows seat 2C, Reserved, Alex, Premium, $25.00. | | |
| 8 | Search – not found | Search `Zelda` | Message says no seat or reservation matches "Zelda". | | |
| 9 | Summary after several reservations | After tests 1–5, press Show Summary Window | Total 30, reserved 2, available 28, revenue $37.00, Premium 1, Standard 0, Economy 1. Same numbers as the text area on the main window. | | |
| 10 | Close and restart | Close the program and run it again | Seats 2C (Alex) and 5A (Sam) are red. Summary matches test 9. | | |
| 11 | Missing file | Close the program, delete `data/reservations.txt`, run it | Program starts with all 30 seats available. No crash and no error. | | |
| 12 | Malformed file data | Close the program, replace the file with the lines below, run it | Warning lists the 6 bad lines. Seats 2C and 4D load. Summary: reserved 2. No crash. | | |

File contents for test 12:

```
# test data
2C|Alex|Premium|25.00
1A|Bob|Premium|abc
garbage
9Z|Xavier|Premium|25.00
1B||Premium|25.00
3A|Dee|Premium|18.00
2C|Duplicate|Premium|25.00
4D|Eve|Standard|18.00
```

The six warnings should be: invalid price `abc` (line 3); wrong number of fields (line 4); unknown seat `9Z` (line 5); empty name (line 6); category mismatch for 3A (line 7); seat 2C already reserved (line 8).

## Extra Tests

| # | Test | Action / Input | Expected Result | Actual Result | Pass/Fail |
|---|---|---|---|---|---|
| 13 | Empty name | Reserve `1A`, leave the name blank, press OK | Error says the name cannot be empty. Seat 1A stays available. | | |
| 14 | Seat does not exist | Enter `7Z` and press Reserve | Error says the seat does not exist. | | |
| 15 | Lower case and spaces | Enter ` 4b ` and reserve for `Lee` | Seat 4B is reserved. | | |
| 16 | Cancel is saved | Cancel `2C`, close, restart | Seat 2C is available after restart. | | |
