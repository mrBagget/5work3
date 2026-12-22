package seatline;

public class SeatInventory {
    private int remaining;
    public SeatInventory(int remaining) { this.remaining = remaining; }
    public synchronized int available() { return remaining; }
    public synchronized void take() { remaining--; }
}
