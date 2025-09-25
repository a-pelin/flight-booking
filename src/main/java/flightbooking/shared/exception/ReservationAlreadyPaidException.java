package flightbooking.shared.exception;

public class ReservationAlreadyPaidException extends RuntimeException {
    public ReservationAlreadyPaidException(String message) {
        super(message);
    }
}
