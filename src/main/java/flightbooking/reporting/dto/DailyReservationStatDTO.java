package flightbooking.reporting.dto;

import lombok.*;

import java.time.LocalDate;

@NoArgsConstructor
@AllArgsConstructor
@Getter @Setter
@Builder
public class DailyReservationStatDTO {
    private LocalDate date;
    private Long count;
}
