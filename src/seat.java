  public class Seat {

    private final String seatNumber;
    private final String category;
    private final double price;
    private boolean reserved;
    private String customerName;

    public Seat(String seatNumber, String category, double price) {
        this.seatNumber = seatNumber;
        this.category = category;
        this.price = price;
        this.reserved = false;
        this.customerName = "";
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public String getCategory() {
        return category;
    }

    public double getPrice() {
        return price;
    }

    public boolean isReserved() {
        return reserved;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getStatus() {
        return reserved ? "Reserved" : "Available";
    }

    public void reserve(String name) {
        if (reserved) {
            throw new IllegalStateException("Seat " + seatNumber
                    + " is already reserved by " + customerName + ".");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name cannot be empty.");
        }
        if (name.contains("|")) {
            throw new IllegalArgumentException("Customer name cannot contain the '|' character.");
        }
        this.reserved = true;
        this.customerName = name.trim();
    }

    public void cancel() {
        if (!reserved) {
            throw new IllegalStateException("Seat " + seatNumber + " is not reserved.");
        }
        this.reserved = false;
        this.customerName = "";
    }

    public String getDetails() {
        String customer = reserved ? customerName : "(none)";
        return "Seat:     " + seatNumber + "\n"
                + "Status:   " + getStatus() + "\n"
                + "Customer: " + customer + "\n"
                + "Category: " + category + "\n"
                + String.format("Price:    $%.2f", price);
    }
}
