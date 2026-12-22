package seatline;

public class App {
    public static void main(String[] args) {
        SeatInventory inventory = new SeatInventory(2);
        PaymentLog payments = new PaymentLog();
        ReservationStore store = new ReservationStore();
        BookingService service = new BookingService(inventory, payments, store);
        System.out.println(service.book("REQ-1", "Alice"));
        System.out.println("Available: " + inventory.available());
        System.out.println("Payments: " + payments.entries());
    }
}
