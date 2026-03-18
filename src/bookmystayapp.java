import java.util.*;

// Domain Model: Room
class Room {
    private String type;
    private double price;
    private String amenities;

    public Room(String type, double price, String amenities) {
        this.type = type;
        this.price = price;
        this.amenities = amenities;
    }

    public String getType() {
        return type;
    }

    public double getPrice() {
        return price;
    }

    public String getAmenities() {
        return amenities;
    }

    public void displayDetails() {
        System.out.println("Room Type: " + type);
        System.out.println("Price: ₹" + price);
        System.out.println("Amenities: " + amenities);
    }
}

// Actor: RoomInventory (same as UC3, read-only used here)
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

    public Set<String> getAllRoomTypes() {
        return inventory.keySet();
    }
}

// Actor: SearchService (READ-ONLY)
class SearchService {

    private RoomInventory inventory;
    private HashMap<String, Room> roomData;

    public SearchService(RoomInventory inventory, HashMap<String, Room> roomData) {
        this.inventory = inventory;
        this.roomData = roomData;
    }

    // Search available rooms (read-only operation)
    public void searchAvailableRooms() {
        System.out.println("\n--- Available Rooms ---");

        boolean found = false;

        for (String type : inventory.getAllRoomTypes()) {
            int available = inventory.getAvailability(type);

            // Validation: show only available rooms
            if (available > 0 && roomData.containsKey(type)) {
                Room room = roomData.get(type);

                room.displayDetails();
                System.out.println("Available Count: " + available);
                System.out.println("------------------------");

                found = true;
            }
        }

        if (!found) {
            System.out.println("No rooms available.");
        }
    }
}

// Main Class (UC4)
public class bookmystayapp {

    public static void main(String[] args) {

        // Step 1: Initialize inventory
        RoomInventory inventory = new RoomInventory();
        inventory.addRoomType("Single", 10);
        inventory.addRoomType("Double", 0);  // unavailable
        inventory.addRoomType("Suite", 2);

        // Step 2: Create room details (domain model)
        HashMap<String, Room> roomData = new HashMap<>();
        roomData.put("Single", new Room("Single", 2000, "WiFi, TV"));
        roomData.put("Double", new Room("Double", 3500, "WiFi, TV, AC"));
        roomData.put("Suite", new Room("Suite", 6000, "WiFi, TV, AC, Mini Bar"));

        // Step 3: Create search service
        SearchService searchService = new SearchService(inventory, roomData);

        // Step 4: Guest searches rooms (READ-ONLY)
        searchService.searchAvailableRooms();
    }
}