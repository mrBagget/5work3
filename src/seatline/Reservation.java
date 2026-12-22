package seatline;

public record Reservation(long id, String requestId, String passenger, int amount) {}
