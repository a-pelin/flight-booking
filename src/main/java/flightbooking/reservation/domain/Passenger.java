package flightbooking.reservation.domain;

import jakarta.persistence.Embeddable;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Setter @Getter
@ToString
@Builder
@Embeddable
public class Passenger {
    private String firstName;
    private String lastName;
}
