package flightbooking.reservation.details;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;

@Data
@Builder
public class FlightInfoDTO {
    private Long flightId;
    private String flightNo;
    private String departureCity;
    private String destinationCity;
    private LocalDateTime departureTime;
    private String airlineCompany;
    private float price;
}