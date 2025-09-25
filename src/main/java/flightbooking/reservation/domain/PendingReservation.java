package flightbooking.reservation.domain;

import flightbooking.flight.domain.Flight;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@NoArgsConstructor
@AllArgsConstructor
@Setter @Getter
@Entity
public class PendingReservation {
    @Id
    @GeneratedValue
    private UUID pendingReservationId;

    @ManyToOne
    @JoinColumn(name = "flightId")
    private Flight flight;

    private int numOfSeats;

    @OneToMany(mappedBy = "pendingReservation", cascade = CascadeType.ALL)
    private List<Seat> seats;

    private Long createdAt;
    private Long expiresAt;
}
