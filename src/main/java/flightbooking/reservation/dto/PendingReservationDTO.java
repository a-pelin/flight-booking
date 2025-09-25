package flightbooking.reservation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.util.List;
import java.util.UUID;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@Builder
public class PendingReservationDTO {
    private UUID pendingReservationId;

    @NotNull
    private Long flightId;

    @Positive
    private int numOfSeats;

    @NotBlank
    private List<SeatDTO> seats;
}
