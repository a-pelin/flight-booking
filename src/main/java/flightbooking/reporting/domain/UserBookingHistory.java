package flightbooking.reporting.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import flightbooking.payment.domain.PaymentStatus;
import flightbooking.reservation.domain.ReservationStatus;
import flightbooking.reservation.domain.Passenger;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;


@NoArgsConstructor
@AllArgsConstructor
@Builder
@Setter @Getter
@ToString
@Entity
public class UserBookingHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userBookingHistoryId;

    private Long userId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;

    private Long reservationId;

    @ElementCollection
    @CollectionTable(name = "booking_history_passengers", joinColumns = @JoinColumn(name = "user_booking_history_id"))
    @JsonIgnore
    private List<Passenger> passengers;

    private int numOfSeats;
    private List<String> seats;
    private ReservationStatus reservationStatus;
    private PaymentStatus paymentStatus;

    private String flightNo;
    private String airlineCompany;
    private String departureCity;
    private String destinationCity;
    private LocalDateTime departureTime;
    private float price;
    private float estimatedTotalPrice;
}
