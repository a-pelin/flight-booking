package flightbooking.flight.domain;

import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface FlightRepository extends JpaRepository<Flight, Long>, JpaSpecificationExecutor<Flight> {
    @Query("SELECT DISTINCT f.departureCity FROM Flight f WHERE LOWER(f.departureCity) LIKE LOWER(CONCAT(:query, '%'))")
    List<String> findDepartureCitiesByQuery(@Param("query") String query);


    @Query("SELECT DISTINCT f.destinationCity FROM Flight f WHERE LOWER(f.destinationCity) LIKE LOWER(CONCAT(:query, '%'))")
    List<String> findDestinationCitiesByQuery(@Param("query") String query);


    @Override
    @EntityGraph(attributePaths = "seats")
    @NotNull
    Optional<Flight> findById(@NotNull Long id);


    @EntityGraph(attributePaths = "seats")
    @NotNull
    List<Flight> findAll();


    @EntityGraph(attributePaths = "seats")
    @Query("SELECT f FROM Flight f WHERE " +
            "LOWER(f.departureCity) = LOWER(:from) AND " +
            "LOWER(f.destinationCity) = LOWER(:to) AND " +
            "f.departureTime BETWEEN :startOfDay AND :endOfDay AND " +
            "f.numberOfAvailableSeats >= :numOfSeats")
    List<Flight> findAvailableFlightsWithSeats(@Param("from") String from, @Param("to") String to,
            @Param("startOfDay") LocalDateTime startOfDay, @Param("endOfDay") LocalDateTime endOfDay,
            @Param("numOfSeats") int numOfSeats
    );


    @Query("SELECT f FROM Flight f JOIN f.seats s WHERE f.departureCity = :departureCity " +
            "AND f.destinationCity = :destinationCity AND FUNCTION('DATE', f.departureTime) = :departureDate " )
    List<Flight> findAllByDepartureCityAndDestinationCityOnDate(
            @Param("departureCity") String departureCity,
            @Param("destinationCity") String destinationCity,
            @Param("departureDate")LocalDate departureDate);

}
