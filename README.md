# Java Seat Reservation System

## Project Description

A Java Swing application for a small theater with 30 seats (5 rows × 6 seats). Users can view seats, reserve and cancel seats, search by seat number or customer name, and view a reservation summary. Reservations are saved to a file and reloaded when the program starts.

## How to Run

Requires JDK 11 or newer. From the project root folder (the one containing `src/` and `data/`):

```bash
mkdir out
javac -d out src/*.java
java -cp out Main
```

On Windows, use `src\*.java` in the `javac` command.

## Seat Categories and Pricing

| Rows | Category | Price |
|---|---|---|
| 1–2 | Premium | $25.00 |
| 3–4 | Standard | $18.00 |
| 5 | Economy | $12.00 |

## Reservation File Format

`data/reservations.txt` is a plain text file with one line per reserved seat. Fields are separated by `|`:

```
seatNumber|customerName|category|price
2C|Alex Kim|Premium|25.00
```

Lines that are blank or start with `#` are ignored. If the file is missing, all seats start available. Malformed lines are skipped and reported in a warning dialog.

## Known Limitations

- Single-user only; the file is not locked.
- Customer names cannot contain `|`.
- Skipped malformed lines are dropped from the file on the next save.
- The program must be run from the project root so the data file path resolves.

## References

- Oracle Java Tutorials – Creating a GUI with Swing: https://docs.oracle.com/javase/tutorial/uiswing/
- Java SE API – `java.nio.file.Files`: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/nio/file/Files.html
- Oracle Tutorial – Exceptions: https://docs.oracle.com/javase/tutorial/essential/exceptions/
