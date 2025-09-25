package flightbooking.reservation.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SeatRepository extends JpaRepository<Seat, Long> {
    Optional<Seat> findByFlight_FlightId(Long flightId);

    @Query("SELECT s FROM Seat s WHERE s.flight.flightId = :flightId AND  s.isAvailable = true")
    List<Seat> findAvailableSeatsByFlightId(@Param("flightId") Long flightId);
}


