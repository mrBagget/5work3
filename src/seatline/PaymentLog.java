package seatline;

import java.util.ArrayList;
import java.util.List;

public class PaymentLog implements PaymentGateway {
    private final List<String> charges = new ArrayList<>();
    public synchronized void charge(String requestId, int amount) {
        charges.add(requestId + ":" + amount);
    }
    public synchronized List<String> entries() { return List.copyOf(charges); }
}
