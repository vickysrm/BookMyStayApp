import java.util.*;

// Actor: Reservation (represents booking intent)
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

    public void display() {
        System.out.println("Guest: " + guestName + " | Requested Room: " + roomType);
    }
}

// Actor: Booking Request Queue (FIFO)
class BookingRequestQueue {

    private Queue<Reservation> queue;

    public BookingRequestQueue() {
        queue = new LinkedList<>();
    }

    // Add booking request (enqueue)
    public void addRequest(Reservation reservation) {
        queue.offer(reservation);
        System.out.println("Request added for " + reservation.getGuestName());
    }

    // View all requests (without removing)
    public void displayQueue() {
        System.out.println("\n--- Booking Request Queue (FIFO Order) ---");

        if (queue.isEmpty()) {
            System.out.println("No pending requests.");
            return;
        }

        for (Reservation r : queue) {
            r.display();
        }
    }

    // Peek next request (no removal)
    public Reservation peekNext() {
        return queue.peek();
    }

    // Get queue size
    public int getQueueSize() {
        return queue.size();
    }
}

// Main Class (UC5)
public class bookmystayapp {

    public static void main(String[] args) {

        // Step 1: Initialize booking queue
        BookingRequestQueue bookingQueue = new BookingRequestQueue();

        // Step 2: Guests submit booking requests
        bookingQueue.addRequest(new Reservation("Alice", "Single"));
        bookingQueue.addRequest(new Reservation("Bob", "Double"));
        bookingQueue.addRequest(new Reservation("Charlie", "Suite"));

        // Step 3: Display queue (FIFO order)
        bookingQueue.displayQueue();

        // Step 4: Show next request to be processed
        Reservation next = bookingQueue.peekNext();
        if (next != null) {
            System.out.println("\nNext request to process:");
            next.display();
        }

        // Step 5: Show queue size
        System.out.println("\nTotal pending requests: " + bookingQueue.getQueueSize());

        // NOTE: No inventory updates or allocation here (as per UC5)
    }
}