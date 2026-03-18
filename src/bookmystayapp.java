import java.util.HashMap;
import java.util.Map;

// Actor: RoomInventory
class RoomInventory {

    private HashMap<String, Integer> inventory;

    // Constructor - initialize inventory
    public RoomInventory() {
        inventory = new HashMap<>();
    }

    // Register room type with count
    public void addRoomType(String type, int count) {
        inventory.put(type, count);
    }

    // Get availability of a specific room type
    public int getAvailability(String type) {
        return inventory.getOrDefault(type, 0);
    }

    // Update availability (increase or decrease)
    public void updateAvailability(String type, int change) {
        if (inventory.containsKey(type)) {
            int current = inventory.get(type);
            int updated = current + change;

            if (updated >= 0) {
                inventory.put(type, updated);
            } else {
                System.out.println("Cannot reduce below 0 for " + type);
            }
        } else {
            System.out.println("Room type not found: " + type);
        }
    }

    // Display all inventory
    public void displayInventory() {
        System.out.println("\n--- Current Room Inventory ---");
        for (Map.Entry<String, Integer> entry : inventory.entrySet()) {
            System.out.println(entry.getKey() + " : " + entry.getValue());
        }
    }
}

// Main class (Version 3.0)
public class bookmystayapp {

    public static void main(String[] args) {

        // Step 1: Initialize inventory
        RoomInventory inventory = new RoomInventory();

        // Step 2: Register room types
        inventory.addRoomType("Single", 10);
        inventory.addRoomType("Double", 5);
        inventory.addRoomType("Suite", 2);

        // Step 3: Display initial inventory
        inventory.displayInventory();

        // Step 4: Check availability
        System.out.println("\nAvailable Single Rooms: " + inventory.getAvailability("Single"));

        // Step 5: Update inventory (booking happens)
        System.out.println("\nBooking 2 Single rooms...");
        inventory.updateAvailability("Single", -2);

        // Step 6: Display updated inventory
        inventory.displayInventory();

        // Step 7: Cancel booking (increase count)
        System.out.println("\nCancelling 1 Single room...");
        inventory.updateAvailability("Single", +1);

        // Final state
        inventory.displayInventory();
    }
}