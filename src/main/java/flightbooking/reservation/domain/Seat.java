package flightbooking.reservation.domain;

import flightbooking.flight.domain.Flight;
import flightbooking.reservation.domain.PendingReservation;
import flightbooking.reservation.domain.Reservation;
import jakarta.persistence.*;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor (access = AccessLevel.PRIVATE)
@Builder
@Getter @Setter
@Entity
public class Seat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long seatId;

    @ManyToOne
    @JoinColumn(name = "flightId", nullable = false)
    private Flight flight;

    @Column(nullable = false)
    private String seatNumber;

    @Column(nullable = false)
    private boolean isAvailable;

    @Version
    private int version;

    private Long heldUntil;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reservationId")
    private Reservation reservation;

    @ManyToOne
    @JoinColumn(name = "pending_reservation_id")
    private PendingReservation pendingReservation;
}
