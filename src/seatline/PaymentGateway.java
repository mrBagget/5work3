package seatline;

public interface PaymentGateway {
    void charge(String requestId, int amount);
}
