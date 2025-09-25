package flightbooking.shared.spec;

import flightbooking.flight.domain.Flight;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class FlightSpecification {
    public static Specification<Flight> hasDepartureCity(String departureCity) {
        return (root, query, cb) -> departureCity == null ? null : cb.equal(cb.lower(root.get("departureCity")), departureCity.trim().toLowerCase());
    }

    public static Specification<Flight> hasDestinationCity(String destinationCity) {
        return (root, query, cb) -> destinationCity == null ? null : cb.equal(cb.lower(root.get("destinationCity")), destinationCity.trim().toLowerCase());
    }

    public static Specification<Flight> hasDepartureTime(LocalDate date) {
        return (root, query, cb) -> {
            if (date == null) return null;

            LocalDateTime startOfDay = date.atStartOfDay();
            LocalDateTime endOfDay = date.atTime(LocalTime.MAX);

            return cb.between(root.get("departureTime"), startOfDay, endOfDay);
        };
    }

    public static Specification<Flight> hasAvailableSeats(int numOfSeats) {
        return (root, query, cb) -> {
            if (numOfSeats <= 0) return null;

            return cb.greaterThanOrEqualTo(root.get("numberOfAvailableSeats"), numOfSeats);
        };
    }
}
