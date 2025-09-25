package flightbooking.flight.dto;

import flightbooking.reservation.dto.SeatDTO;
import jakarta.validation.constraints.*;
import flightbooking.shared.validation.DifferentCities;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


import java.time.ZonedDateTime;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter @Setter
@DifferentCities
public class FlightDTO {
    private Long flightId;

    @NotBlank(message = "flightNo cannot be blank or null")
    @Size(min = 2, max = 10)
    private String flightNo;

    @NotBlank(message = "departureCity cannot be blank.")
    @Size(min = 2, max = 30)
    private String departureCity;

    @NotBlank(message = "destinationCity cannot be blank.")
    @Size(min = 2, max = 30)
    private String destinationCity;

    @Future(message = "The date must be in the future.")
    @NotNull
    private ZonedDateTime departureTime;

    @Positive(message = "distance must be greater then zero.")
    private int distance;

    @Positive(message = "duration must be greater then zero.")
    private long duration;

    @NotBlank(message = "airlineCompany cannot be blank.")
    @Size(min = 2, max = 50)
    private String airlineCompany;

    @DecimalMin(value = "0.0", inclusive = false)
    @Digits(integer = 6, fraction = 2)
    private float price;
    private float estimatedTotalPrice;

    @Positive(message = "total number of seats must be greater then zero")
    private int totalNumberOfSeats;
    private List<SeatDTO> seats;
}

