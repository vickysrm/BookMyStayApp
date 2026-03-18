import java.util.*;

// Custom Exception for invalid booking scenarios
class InvalidBookingException extends Exception {
    public InvalidBookingException(String message) {
        super(message);
    }
}

// Reservation
class Reservation {
    private String guestName;
    private String roomType;

    public Reservation(String guestName, String roomType) {
        this.guestName = guestName;
        this.roomType = roomType;
    }

    public String getGuestName() {
        return guestName;
    }

    public String getRoomType() {
        return roomType;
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
        return inventory.getOrDefault(type, -1); // -1 = invalid type
    }

    public void decrementRoom(String type) throws InvalidBookingException {
        int current = getAvailability(type);

        if (current < 0) {
            throw new InvalidBookingException("Invalid room type: " + type);
        }

        if (current == 0) {
            throw new InvalidBookingException("No rooms available for: " + type);
        }

        inventory.put(type, current - 1);
    }
}

// Validator (Fail-Fast)
class BookingValidator {

    public static void validate(Reservation r, RoomInventory inventory)
            throws InvalidBookingException {

        if (r.getGuestName() == null || r.getGuestName().trim().isEmpty()) {
            throw new InvalidBookingException("Guest name cannot be empty");
        }

        if (r.getRoomType() == null || r.getRoomType().trim().isEmpty()) {
            throw new InvalidBookingException("Room type cannot be empty");
        }

        if (inventory.getAvailability(r.getRoomType()) == -1) {
            throw new InvalidBookingException("Room type does not exist: " + r.getRoomType());
        }
    }
}

// Booking Service
class BookingService {

    private RoomInventory inventory;

    public BookingService(RoomInventory inventory) {
        this.inventory = inventory;
    }

    public void processBooking(Reservation r) {
        try {
            // Step 1: Validate (Fail-Fast)
            BookingValidator.validate(r, inventory);

            // Step 2: Allocate (safe decrement)
            inventory.decrementRoom(r.getRoomType());

            // Step 3: Confirm booking
            System.out.println("Booking successful for " + r.getGuestName() +
                    " | Room Type: " + r.getRoomType());

        } catch (InvalidBookingException e) {
            // Graceful error handling
            System.out.println("Booking failed: " + e.getMessage());
        }
    }
}

// Main Class (UC9)
public class bookmystayapp {

    public static void main(String[] args) {

        // Step 1: Setup inventory
        RoomInventory inventory = new RoomInventory();
        inventory.addRoomType("Single", 1);
        inventory.addRoomType("Double", 0);

        // Step 2: Booking service
        BookingService service = new BookingService(inventory);

        // Step 3: Test cases

        // ✅ Valid booking
        service.processBooking(new Reservation("Alice", "Single"));

        // ❌ Invalid room type
        service.processBooking(new Reservation("Bob", "Suite"));

        // ❌ No availability
        service.processBooking(new Reservation("Charlie", "Double"));

        // ❌ Empty guest name
        service.processBooking(new Reservation("", "Single"));

        // ❌ Empty room type
        service.processBooking(new Reservation("David", ""));
    }
}