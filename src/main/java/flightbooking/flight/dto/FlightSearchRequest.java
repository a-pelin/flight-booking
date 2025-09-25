package flightbooking.flight.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;

@Data
public class FlightSearchRequest {
    @NotBlank
    private String from;

    @NotBlank
    private String to;

    @NotBlank
    private LocalDate date;

    @Min(1)
    private int seats;
}
