package flightbooking.reservation.app;

import flightbooking.reservation.domain.Seat;
import flightbooking.shared.exception.FlightNotFoundException;
import flightbooking.shared.exception.SeatNotFoundException;
import flightbooking.reservation.domain.SeatRepository;
import flightbooking.flight.domain.Flight;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
public class SeatService {
    @Autowired
    private SeatRepository seatRepository;

    public List<Seat> createSeat(Flight flight, int numSeats) {
        return IntStream.rangeClosed(1, numSeats)
                .mapToObj(i -> {
                    Seat seat = new Seat();
                    seat.setAvailable(true);
                    seat.setFlight(flight);
                    seat.setSeatNumber("A" + i);
                    return seat;
                }).collect(Collectors.toList());
    }

    public Seat getSeatById(Long seatId) {
        return seatRepository.findById(seatId)
                .orElseThrow(() -> new SeatNotFoundException("Seat with ID " + seatId + " not found."));
    }

    public Seat getSeatByFlightId(Long flightId) {
        return seatRepository.findByFlight_FlightId(flightId)
                .orElseThrow(() -> new FlightNotFoundException("Flight with ID: " + flightId + " not found."));
    }

    public Seat updateSeatByFlightId(Long flightId, Seat updatedSeat) {
        Seat seat = seatRepository.findByFlight_FlightId(flightId)
                .orElseThrow(() -> new FlightNotFoundException("Flight with ID " + flightId + " not found."));

       seat.setSeatNumber(updatedSeat.getSeatNumber());
       seat.setHeldUntil(updatedSeat.getHeldUntil());

       return seat;
    }

    public void deleteSeat(Long seatId) {
        seatRepository.deleteById(seatId);
    }

    public List<Seat> getAvailableSeatByFlightId(Long flightId) {
        return seatRepository.findAvailableSeatsByFlightId(flightId);
    }
}
