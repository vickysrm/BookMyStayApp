import java.util.*;

// Reservation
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

    public String getRoomType() {
        return roomType;
    }

    public String getGuestName() {
        return guestName;
    }
}

// Inventory Service
class RoomInventory {
    private HashMap<String, Integer> inventory;

    public RoomInventory() {
        inventory = new HashMap<>();
    }

    public void addRoomType(String type, int count) {
        inventory.put(type, count);
    }

    public int getAvailability(String type) {
        return inventory.getOrDefault(type, 0);
    }

    public void incrementRoom(String type) {
        inventory.put(type, getAvailability(type) + 1);
    }

    public void displayInventory() {
        System.out.println("\n--- Inventory State ---");
        for (Map.Entry<String, Integer> entry : inventory.entrySet()) {
            System.out.println(entry.getKey() + " : " + entry.getValue());
        }
    }
}

// Booking History
class BookingHistory {
    private HashMap<String, Reservation> confirmedBookings;

    public BookingHistory() {
        confirmedBookings = new HashMap<>();
    }

    public void addReservation(Reservation r) {
        confirmedBookings.put(r.getReservationId(), r);
    }

    public Reservation getReservation(String id) {
        return confirmedBookings.get(id);
    }

    public void removeReservation(String id) {
        confirmedBookings.remove(id);
    }

    public void displayHistory() {
        System.out.println("\n--- Active Bookings ---");
        for (Reservation r : confirmedBookings.values()) {
            System.out.println(r.getReservationId() + " | " +
                    r.getGuestName() + " | " + r.getRoomType());
        }
    }
}

// Cancellation Service (Rollback Logic)
class CancellationService {

    private RoomInventory inventory;
    private BookingHistory history;

    // Stack for rollback tracking (LIFO)
    private Stack<String> rollbackStack;

    public CancellationService(RoomInventory inventory, BookingHistory history) {
        this.inventory = inventory;
        this.history = history;
        rollbackStack = new Stack<>();
    }

    public void cancelBooking(String reservationId) {

        System.out.println("\nProcessing cancellation for ID: " + reservationId);

        // Step 1: Validate existence
        Reservation r = history.getReservation(reservationId);

        if (r == null) {
            System.out.println("Cancellation failed: Reservation not found.");
            return;
        }

        String roomType = r.getRoomType();

        // Step 2: Push to rollback stack
        rollbackStack.push(reservationId);

        // Step 3: Restore inventory
        inventory.incrementRoom(roomType);

        // Step 4: Remove booking from history
        history.removeReservation(reservationId);

        // Step 5: Confirmation
        System.out.println("Cancellation successful for " + r.getGuestName());
        System.out.println("Room released: " + reservationId);
    }

    public void displayRollbackStack() {
        System.out.println("\n--- Rollback Stack (Recent Cancellations) ---");
        System.out.println(rollbackStack);
    }
}

// Main Class (UC10)
public class bookmystayapp {

    public static void main(String[] args) {

        // Step 1: Setup inventory
        RoomInventory inventory = new RoomInventory();
        inventory.addRoomType("Single", 0);
        inventory.addRoomType("Double", 1);

        // Step 2: Setup booking history
        BookingHistory history = new BookingHistory();

        Reservation r1 = new Reservation("SI1", "Alice", "Single");
        Reservation r2 = new Reservation("DO2", "Bob", "Double");

        history.addReservation(r1);
        history.addReservation(r2);

        // Step 3: Cancellation service
        CancellationService service = new CancellationService(inventory, history);

        // Step 4: Perform cancellations
        service.cancelBooking("SI1"); // valid
        service.cancelBooking("XX9"); // invalid

        // Step 5: Display updated state
        history.displayHistory();
        inventory.displayInventory();
        service.displayRollbackStack();
    }
}