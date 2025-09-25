package flightbooking.reservation.details;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class ReservationDetailsDTO {
    private Long reservationId;
    private String email;
    private String phone;
    private int numOfSeats;
    private LocalDateTime reservationTime;
    private LocalDateTime expirationTime;
    private String reservationStatus;
    private String paymentStatus;

    private FlightInfoDTO flight;
    private UserInfoDTO user;

    private List<PassengerInfoDTO> passengers;
    private List<String> seatNumbers;
}

