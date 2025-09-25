package flightbooking.shared.exception;


public class PendingReservationException extends RuntimeException {
    public PendingReservationException(String message) {
        super(message);
    }
}
