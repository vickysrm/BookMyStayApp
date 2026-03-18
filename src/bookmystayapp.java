import java.util.*;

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

// Thread-Safe Inventory
class RoomInventory {
    private HashMap<String, Integer> inventory;

    public RoomInventory() {
        inventory = new HashMap<>();
    }

    public synchronized void addRoomType(String type, int count) {
        inventory.put(type, count);
    }

    public synchronized int getAvailability(String type) {
        return inventory.getOrDefault(type, 0);
    }

    // Critical Section (Thread-safe allocation)
    public synchronized boolean allocateRoom(String type) {
        int available = inventory.getOrDefault(type, 0);

        if (available > 0) {
            inventory.put(type, available - 1);
            return true;
        }
        return false;
    }

    public synchronized void displayInventory() {
        System.out.println("\n--- Final Inventory ---");
        for (Map.Entry<String, Integer> entry : inventory.entrySet()) {
            System.out.println(entry.getKey() + " : " + entry.getValue());
        }
    }
}

// Thread-Safe Booking Queue
class BookingRequestQueue {
    private Queue<Reservation> queue = new LinkedList<>();

    // synchronized enqueue
    public synchronized void addRequest(Reservation r) {
        queue.offer(r);
    }

    // synchronized dequeue
    public synchronized Reservation getNextRequest() {
        return queue.poll();
    }
}

// Booking Processor (Thread)
class BookingProcessor extends Thread {

    private BookingRequestQueue queue;
    private RoomInventory inventory;

    public BookingProcessor(String name, BookingRequestQueue queue, RoomInventory inventory) {
        super(name);
        this.queue = queue;
        this.inventory = inventory;
    }

    @Override
    public void run() {
        while (true) {
            Reservation r;

            // Critical section: safely get request
            synchronized (queue) {
                r = queue.getNextRequest();
            }

            if (r == null) break;

            // Critical section: allocate room safely
            synchronized (inventory) {
                boolean success = inventory.allocateRoom(r.getRoomType());

                if (success) {
                    System.out.println(getName() + " booked for " +
                            r.getGuestName() + " (" + r.getRoomType() + ")");
                } else {
                    System.out.println(getName() + " failed for " +
                            r.getGuestName() + " (No availability)");
                }
            }
        }
    }
}

// Main Class
public class bookmystayapp {

    public static void main(String[] args) {

        // Step 1: Shared Inventory
        RoomInventory inventory = new RoomInventory();
        inventory.addRoomType("Single", 2);

        // Step 2: Shared Queue
        BookingRequestQueue queue = new BookingRequestQueue();

        // Simulate multiple guest requests
        queue.addRequest(new Reservation("Alice", "Single"));
        queue.addRequest(new Reservation("Bob", "Single"));
        queue.addRequest(new Reservation("Charlie", "Single"));
        queue.addRequest(new Reservation("David", "Single"));

        // Step 3: Multiple threads (concurrent processors)
        BookingProcessor t1 = new BookingProcessor("Thread-1", queue, inventory);
        BookingProcessor t2 = new BookingProcessor("Thread-2", queue, inventory);

        // Step 4: Start threads
        t1.start();
        t2.start();

        // Step 5: Wait for completion
        try {
            t1.join();
            t2.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Step 6: Final state
        inventory.displayInventory();
    }
}