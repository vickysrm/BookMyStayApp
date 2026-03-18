import java.util.*;

// Reservation (extended for history tracking)
class Reservation {
    private String reservationId;
    private String guestName;
    private String roomType;

    public Reservation(String reservationId, String guestName, String roomType) {
        this.reservationId = reservationId;
        this.guestName = guestName;
        this.roomType = roomType;
    }

    public String getReservationId() {
        return reservationId;
    }

    public String getGuestName() {
        return guestName;
    }

    public String getRoomType() {
        return roomType;
    }

    public void display() {
        System.out.println("Reservation ID: " + reservationId +
                " | Guest: " + guestName +
                " | Room Type: " + roomType);
    }
}

// Booking History (stores confirmed bookings)
class BookingHistory {

    // List preserves insertion order
    private List<Reservation> history;

    public BookingHistory() {
        history = new ArrayList<>();
    }

    // Add confirmed reservation
    public void addReservation(Reservation r) {
        history.add(r);
        System.out.println("Added to history: " + r.getReservationId());
    }

    // Retrieve all reservations
    public List<Reservation> getAllReservations() {
        return history;
    }

    // Display history
    public void displayHistory() {
        System.out.println("\n--- Booking History ---");

        if (history.isEmpty()) {
            System.out.println("No bookings found.");
            return;
        }

        for (Reservation r : history) {
            r.display();
        }
    }
}

// Booking Report Service
class BookingReportService {

    private BookingHistory history;

    public BookingReportService(BookingHistory history) {
        this.history = history;
    }

    // Generate summary report
    public void generateSummaryReport() {
        System.out.println("\n--- Booking Summary Report ---");

        List<Reservation> reservations = history.getAllReservations();

        if (reservations.isEmpty()) {
            System.out.println("No data available.");
            return;
        }

        // Count bookings per room type
        HashMap<String, Integer> report = new HashMap<>();

        for (Reservation r : reservations) {
            String type = r.getRoomType();
            report.put(type, report.getOrDefault(type, 0) + 1);
        }

        // Display report
        for (Map.Entry<String, Integer> entry : report.entrySet()) {
            System.out.println("Room Type: " + entry.getKey() +
                    " | Bookings: " + entry.getValue());
        }

        System.out.println("Total Bookings: " + reservations.size());
    }
}

// Main Class (UC8)
public class bookmystayapp {

    public static void main(String[] args) {

        // Step 1: Initialize booking history
        BookingHistory history = new BookingHistory();

        // Step 2: Simulate confirmed bookings (from UC6)
        Reservation r1 = new Reservation("SI1", "Alice", "Single");
        Reservation r2 = new Reservation("SI2", "Bob", "Single");
        Reservation r3 = new Reservation("DO3", "Charlie", "Double");

        // Step 3: Add to history
        history.addReservation(r1);
        history.addReservation(r2);
        history.addReservation(r3);

        // Step 4: Display full history (Admin view)
        history.displayHistory();

        // Step 5: Generate report
        BookingReportService reportService = new BookingReportService(history);
        reportService.generateSummaryReport();

        // NOTE: No modification to history during reporting
    }
}