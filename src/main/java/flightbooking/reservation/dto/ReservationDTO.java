package flightbooking.reservation.dto;

import flightbooking.payment.domain.PaymentStatus;
import flightbooking.reservation.domain.ReservationStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@NoArgsConstructor
@AllArgsConstructor
@Setter @Getter
@ToString
@Builder
public class ReservationDTO {
    private Long reservationId;

    @NotNull(message = "Flight ID is required")
    private Long flightId;

    private Long userId;

    @NotBlank(message = "Contact email is required")
    @Email(message = "Email must be valid")
    private String email;

    @NotBlank(message = "Contact phone is required")
    @Pattern(regexp = "^\\+?[0-9]{7,15}$", message = "Phone must be a valid number")
    private String phone;

    @Size(min = 1, message = "At least one passenger is required")
    @Valid
    private List<PassengerDTO> passengers;

    @Positive(message = "Number of seats must be greater than zero")
    private int numOfSeats;

    private List<String> seats;

    private LocalDateTime reservationTime;

    private PaymentStatus paymentStatus;
    private ReservationStatus reservationStatus;

    private UUID pendingReservationId;
}
