package seatline;

public class SeatInventory {
    private int remaining;

    public SeatInventory(int remaining) {
        if (remaining < 0) throw new IllegalArgumentException("remaining must be >= 0");
        this.remaining = remaining;
    }

    public synchronized int available() {
        return remaining;
    }

    public synchronized boolean tryTake() {
        if (remaining <= 0) return false;
        remaining--;
        return true;
    }

    public synchronized void take() {
        if (!tryTake()) throw new IllegalStateException("sold out");
    }
}