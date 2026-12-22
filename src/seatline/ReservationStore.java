package seatline;

import java.util.ArrayList;
import java.util.List;

public class ReservationStore {
    private final List<Reservation> records = new ArrayList<>();
    public synchronized Reservation add(String requestId, String passenger, int amount) {
        Reservation r = new Reservation(records.size() + 1L, requestId, passenger, amount);
        records.add(r);
        return r;
    }
    public synchronized List<Reservation> all() { return List.copyOf(records); }
}
