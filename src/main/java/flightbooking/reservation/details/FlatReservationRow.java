package flightbooking.reservation.details;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;

public interface FlatReservationRow {
    Long getReservationId();
    String getEmail();
    String getPhone();
    int getNumOfSeats();
    LocalDateTime getReservationTime();
    LocalDateTime getExpirationTime();
    String getReservationStatus();
    String getPaymentStatus();

    // Flight
    Long getFlightId();
    String getFlightNo();
    String getDepartureCity();
    String getDestinationCity();
    LocalDateTime getDepartureTime();
    String getAirlineCompany();
    float getPrice();

    // User
    Long getUserId();
    String getUserFirstName();
    String getUserLastName();
    String getUserEmail();

    // Passenger
    String getPassengerFirstName();
    String getPassengerLastName();

    // Seat
    String getSeatNumber();
}

