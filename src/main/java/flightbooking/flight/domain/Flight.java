package flightbooking.flight.domain;

import flightbooking.reservation.domain.Reservation;
import flightbooking.reservation.domain.Seat;
import jakarta.persistence.*;
import lombok.*;

import java.time.ZonedDateTime;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor (access = AccessLevel.PRIVATE)
@Builder
@Getter @Setter
@Entity
public class Flight {
    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long flightId;

    private String flightNo;
    private String departureCity;
    private String destinationCity;
    private ZonedDateTime departureTime;
    private int distance;
    private long duration;
    private float price;

    private String airlineCompany;

    private int totalNumberOfSeats;
    private int numberOfAvailableSeats;

    @OneToMany(mappedBy = "flight", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Seat> seats;

    @OneToMany(mappedBy = "flight", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Reservation> reservations;

    @Override
    public String toString() {
        return "Flight{" +
                "flightId=" + flightId +
                ", departureCity='" + departureCity + '\'' +
                ", destinationCity='" + destinationCity + '\'' +
                ", departureTime=" + departureTime +
                ", distance=" + distance +
                ", duration=" + duration +
                ", airlineCompany='" + airlineCompany + '\'' +
                ", price=" + price +
                '}';
    }
}

