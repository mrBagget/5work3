package seatline;

public class BookingService {
    private final SeatInventory inventory;
    private final PaymentGateway payments;
    private final ReservationStore store;
    public BookingService(SeatInventory inventory, PaymentGateway payments, ReservationStore store) {
        this.inventory = inventory; this.payments = payments; this.store = store;
    }
    public Reservation book(String requestId, String passenger) {
        if (inventory.available() == 0) throw new IllegalStateException("sold out");
        inventory.take();
        payments.charge(requestId, 1000);
        return store.add(requestId, passenger, 1000);
    }
}
