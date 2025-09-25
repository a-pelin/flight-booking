package flightbooking.reservation.domain;

import flightbooking.user.domain.User;
import flightbooking.reporting.dto.RouteStatsDTO;
import flightbooking.reservation.details.FlatReservationRow;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByEmail(String email);

    @EntityGraph(attributePaths = {"passengers", "seats"})
    @Query("SELECT r FROM Reservation r WHERE r.reservationId = :id")
    Optional<Reservation> findReservationWithDetailsById(@Param("id") Long id);


    @Query("SELECT r.reservationId FROM Reservation r WHERE r.user = :user")
    List<Long> findReservationIdsByUser(@Param("user") User user);


    @EntityGraph(attributePaths = {"flight", "user", "passengers", "seats"})
    @Query("SELECT r FROM Reservation r WHERE r.user.userId = :userId")
    List<Reservation> findAllByUserIdWithGraph(Long userId);


    @EntityGraph(value = "Reservation.withAll", type = EntityGraph.EntityGraphType.LOAD)
    @Query("SELECT r FROM Reservation r")
    @NotNull
    List<Reservation> findAll();


    @Query("SELECT r FROM Reservation r JOIN FETCH r.seats WHERE r.reservationId = :id")
    Reservation findByIdWithSeats(Long id);


    @Query("SELECT FUNCTION('DATE', r.reservationTime) AS date, COUNT(r) * 1L AS count " +
            "FROM Reservation r WHERE r.reservationTime >= :startDate " +
            "GROUP BY FUNCTION('DATE', r.reservationTime) ORDER BY date")
    List<Object[]> countReservationByDay(@Param("startDate")LocalDateTime startDate);


    @Query("SELECT r.reservationTime FROM Reservation r WHERE r.reservationTime >= :startDate")
    List<Long> getAllTimestampsFromLast30Days(@Param("startDate") Long startDate);


    @Query("SELECT new flightbooking.reporting.dto.RouteStatsDTO(CONCAT(f.departureCity, ' -> ', f.destinationCity), COUNT(r) * 1L) " +
            "FROM Reservation r JOIN r.flight f WHERE r.reservationTime >= :startDate " +
            "GROUP BY f.departureCity, f.destinationCity ORDER BY COUNT(r) DESC")
    List<RouteStatsDTO> findTopRoutes(@Param("startDate") LocalDateTime startDate);


    List<Reservation> findAllByExpirationTimeBeforeAndReservationStatus(LocalDateTime expirationTime, ReservationStatus status);


    @Query(value = """
            SELECT r.reservation_id AS reservationId, r.email AS email, r.phone AS phone, r.num_of_seats AS numOfSeats,
                r.reservation_time AS reservationTime, r.expiration_time AS expirationTime, r.reservation_status AS reservationStatus,
                r.payment_status AS paymentStatus,
                f.flight_id AS flightId, f.flight_no AS flightNo, f.departure_city AS departureCity, f.destination_city AS destinationCity,
                f.departure_time AS departureTime, f.airline_company AS airlineCompany, f.price AS price,
                u.user_id AS userId, u.first_name AS userFirstName, u.last_name AS userLastName, u.email AS userEmail,
                p.first_name AS passengerFirstName, p.last_name AS passengerLastName,
                s.seat_number AS seatNumber
            FROM reservation r LEFT JOIN flight f ON r.flight_id = f.flight_id
            LEFT JOIN user u ON r.user_id = u.user_id
            LEFT JOIN reservation_passengers p ON r.reservation_id = p.reservation_id
            LEFT JOIN seat s ON r.reservation_id = s.reservation_id
            WHERE r.flight_id = :flightId
            """, nativeQuery = true)
    List<FlatReservationRow> findAllByFlight_FlightId(@Param("flightId") Long flightId);


    @Query(value = """
            SELECT r.reservation_id AS reservationId, r.email AS email, r.phone AS phone, r.num_of_seats AS numOfSeats,
                r.reservation_time AS reservationTime, r.expiration_time AS expirationTime, r.reservation_status AS reservationStatus,
                r.payment_status AS paymentStatus,
                f.flight_id AS flightId, f.flight_no AS flightNo, f.departure_city AS departureCity, f.destination_city AS destinationCity,
                f.departure_time AS departureTime, f.airline_company AS airlineCompany, f.price AS price,
                u.user_id AS userId, u.first_name AS userFirstName, u.last_name AS userLastName, u.email AS userEmail,
                p.first_name AS passengerFirstName, p.last_name AS passengerLastName,
                s.seat_number AS seatNumber
            FROM reservation r LEFT JOIN flight f ON r.flight_id = f.flight_id
            LEFT JOIN user u ON r.user_id = u.user_id
            LEFT JOIN reservation_passengers p ON r.reservation_id = p.reservation_id
            LEFT JOIN seat s ON r.reservation_id = s.reservation_id
            WHERE r.user_id = :userId
            """, nativeQuery = true)
    List<FlatReservationRow> findAllByUser_UserId(@Param("userId") Long userId);


    @Query(value = "SELECT r.reservation_id, r.email, r.phone, r.num_of_seats, r.reservation_time, r.expiration_time, " +
            "r.reservation_status, r.payment_status, f.flight_id, f.flight_no, f.departure_city, f.destination_city, " +
            "f.departure_time, f.airline_company, f.price, " +
            "u.user_id, p.first_name, p.last_name, s.seat_number " +
            "FROM reservation r LEFT JOIN flight f ON r.flight_id = f.flight_id " +
            "LEFT JOIN user u ON r.user_id = u.user_id LEFT JOIN reservation_passengers p ON r.reservation_id = p.reservation_id " +
            "LEFT JOIN seat s ON r.reservation_id = s.reservation_id;", nativeQuery = true)
    @NotNull
    List<Reservation> findAllReservation();


    @Query(value = """
            SELECT r.reservation_id AS reservationId, r.email AS email, r.phone AS phone, r.num_of_seats AS numOfSeats,
                r.reservation_time AS reservationTime, r.expiration_time AS expirationTime, r.reservation_status AS reservationStatus,
                r.payment_status AS paymentStatus,
                f.flight_id AS flightId, f.flight_no AS flightNo, f.departure_city AS departureCity, f.destination_city AS destinationCity,
                f.departure_time AS departureTime, f.airline_company AS airlineCompany, f.price AS price,
                u.user_id AS userId, u.first_name AS userFirstName, u.last_name AS userLastName, u.email AS userEmail,
                p.first_name AS passengerFirstName, p.last_name AS passengerLastName,
                s.seat_number AS seatNumber
            FROM reservation r LEFT JOIN flight f ON r.flight_id = f.flight_id
            LEFT JOIN user u ON r.user_id = u.user_id
            LEFT JOIN reservation_passengers p ON r.reservation_id = p.reservation_id
            LEFT JOIN seat s ON r.reservation_id = s.reservation_id
            WHERE r.reservation_id = :reservationId
            """, nativeQuery = true)
    List<FlatReservationRow> findByReservationId(@Param("reservationId") Long reservationId);


    @Query(value = """
            SELECT r.reservation_id AS reservationId, r.email AS email, r.phone AS phone, r.num_of_seats AS numOfSeats,
                r.reservation_time AS reservationTime, r.expiration_time AS expirationTime, r.reservation_status AS reservationStatus,
                r.payment_status AS paymentStatus,
                f.flight_id AS flightId, f.flight_no AS flightNo, f.departure_city AS departureCity, f.destination_city AS destinationCity,
                f.departure_time AS departureTime, f.airline_company AS airlineCompany, f.price AS price,
                u.user_id AS userId, u.first_name AS userFirstName, u.last_name AS userLastName, u.email AS userEmail,
                p.first_name AS passengerFirstName, p.last_name AS passengerLastName,
                s.seat_number AS seatNumber
            FROM reservation r LEFT JOIN flight f ON r.flight_id = f.flight_id
            LEFT JOIN user u ON r.user_id = u.user_id
            LEFT JOIN reservation_passengers p ON r.reservation_id = p.reservation_id
            LEFT JOIN seat s ON r.reservation_id = s.reservation_id
            """, nativeQuery = true)
    List<FlatReservationRow> findAllReservationData();
}
