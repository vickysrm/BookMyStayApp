import java.util.*;

// Reservation (from UC5)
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
        return inventory.getOrDefault(type, 0);
    }

    public void decrementRoom(String type) {
        int current = inventory.getOrDefault(type, 0);
        if (current > 0) {
            inventory.put(type, current - 1);
        }
    }

    public void displayInventory() {
        System.out.println("\n--- Current Inventory ---");
        for (Map.Entry<String, Integer> entry : inventory.entrySet()) {
            System.out.println(entry.getKey() + " : " + entry.getValue());
        }
    }
}

// Booking Request Queue (FIFO)
class BookingRequestQueue {
    private Queue<Reservation> queue = new LinkedList<>();

    public void addRequest(Reservation r) {
        queue.offer(r);
    }

    public Reservation getNextRequest() {
        return queue.poll(); // dequeue
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }
}

// Booking Service (Core UC6 Logic)
class BookingService {

    private RoomInventory inventory;

    // Track allocated room IDs globally (uniqueness)
    private Set<String> allocatedRoomIds;

    // Track room type → allocated room IDs
    private HashMap<String, Set<String>> allocationMap;

    private int idCounter = 1;

    public BookingService(RoomInventory inventory) {
        this.inventory = inventory;
        allocatedRoomIds = new HashSet<>();
        allocationMap = new HashMap<>();
    }

    // Generate unique room ID
    private String generateRoomId(String type) {
        String id;
        do {
            id = type.substring(0, 2).toUpperCase() + idCounter++;
        } while (allocatedRoomIds.contains(id));

        return id;
    }

    // Process booking request
    public void processRequest(Reservation r) {
        String type = r.getRoomType();

        System.out.println("\nProcessing request for " + r.getGuestName());

        // Step 1: Check availability
        if (inventory.getAvailability(type) <= 0) {
            System.out.println("Booking failed: No rooms available for " + type);
            return;
        }

        // Step 2: Generate unique room ID
        String roomId = generateRoomId(type);

        // Step 3: Store in global set (uniqueness)
        allocatedRoomIds.add(roomId);

        // Step 4: Map room type → allocated IDs
        allocationMap.putIfAbsent(type, new HashSet<>());
        allocationMap.get(type).add(roomId);

        // Step 5: Update inventory immediately
        inventory.decrementRoom(type);

        // Step 6: Confirm reservation
        System.out.println("Booking Confirmed!");
        System.out.println("Guest: " + r.getGuestName());
        System.out.println("Room Type: " + type);
        System.out.println("Allocated Room ID: " + roomId);
    }

    public void displayAllocations() {
        System.out.println("\n--- Allocation Summary ---");
        for (String type : allocationMap.keySet()) {
            System.out.println(type + " Rooms: " + allocationMap.get(type));
        }
    }
}

// Main Class (UC6)
public class bookmystayapp {

    public static void main(String[] args) {

        // Step 1: Setup inventory
        RoomInventory inventory = new RoomInventory();
        inventory.addRoomType("Single", 2);
        inventory.addRoomType("Double", 1);

        // Step 2: Setup queue
        BookingRequestQueue queue = new BookingRequestQueue();
        queue.addRequest(new Reservation("Alice", "Single"));
        queue.addRequest(new Reservation("Bob", "Single"));
        queue.addRequest(new Reservation("Charlie", "Single")); // should fail
        queue.addRequest(new Reservation("David", "Double"));

        // Step 3: Booking service
        BookingService service = new BookingService(inventory);

        // Step 4: Process queue (FIFO)
        while (!queue.isEmpty()) {
            Reservation r = queue.getNextRequest();
            service.processRequest(r);
        }

        // Step 5: Show final state
        service.displayAllocations();
        inventory.displayInventory();
    }
}