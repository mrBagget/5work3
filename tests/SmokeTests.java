import seatline.*;

public class SmokeTests {
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
    public static void main(String[] args) {
        SeatInventory inventory = new SeatInventory(2);
        PaymentLog payments = new PaymentLog();
        ReservationStore store = new ReservationStore();
        BookingService service = new BookingService(inventory, payments, store);
        check(service.book("R1", "Alice").amount() == 1000, "price");
        check(inventory.available() == 1, "remaining");
        service.book("R2", "Bob");
        check(store.all().size() == 2 && payments.entries().size() == 2, "records");
        boolean rejected = false;
        try { service.book("R3", "Cleo"); } catch (IllegalStateException e) { rejected = true; }
        check(rejected && inventory.available() == 0, "sold out");
        System.out.println("PASS: sequential booking scenarios");
    }
}
