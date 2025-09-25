package flightbooking.reservation.domain;

import flightbooking.payment.domain.PaymentStatus;
import flightbooking.flight.domain.Flight;
import flightbooking.user.domain.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@NamedEntityGraph(
        name = "Reservation.withAll",
        attributeNodes = {
                @NamedAttributeNode("flight"),
                @NamedAttributeNode("user"),
                @NamedAttributeNode("seats"),
                @NamedAttributeNode("passengers")
        }
)
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Setter @Getter
@Entity
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long reservationId;

    @ManyToOne
    @JoinColumn(name = "flightId")
    private Flight flight;

    @ManyToOne
    @JoinColumn(name = "userId")
    private User user;

    @Column(length = 100)
    private String email;

    @Column(length = 20)
    private String phone;

    @ElementCollection
    @CollectionTable(name = "reservation_passengers", joinColumns = @JoinColumn(name = "reservationId"))
    private List<Passenger> passengers;

    @OneToMany(mappedBy = "reservation", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Seat> seats;
    private int numOfSeats;

    private LocalDateTime reservationTime;
    private LocalDateTime expirationTime;

    @Enumerated(EnumType.STRING)
    private ReservationStatus reservationStatus;
    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus;

    @Transient
    private UUID pendingReservationId;

    @Override
    public String toString() {
        return "Reservation{" +
                "id=" + reservationId +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", numOfSeats=" + numOfSeats +
                ", reservationTime=" + reservationTime +
                ", reservationStatus=" + reservationStatus +
                ", paymentStatus=" + paymentStatus +
                '}';
    }
}
