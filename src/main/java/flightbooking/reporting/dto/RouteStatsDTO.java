package flightbooking.reporting.dto;

import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter @Setter
@Builder
public class RouteStatsDTO {
    private String route;
    private long reservations;
}
