package flightbooking.reservation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Setter @Getter
public class SeatDTO {
    @NotBlank(message = "seat number cannot be blank or null.")
    @Size(min = 2)
    private String seatNumber;

    private boolean isAvailable;
}
