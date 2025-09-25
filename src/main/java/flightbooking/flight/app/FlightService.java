package flightbooking.flight.app;

import flightbooking.reservation.domain.Seat;
import flightbooking.flight.dto.FlightDTO;
import flightbooking.flight.domain.FlightRepository;
import flightbooking.reservation.app.SeatService;
import flightbooking.shared.mapper.FlightMapper;
import flightbooking.shared.spec.FlightSpecification;
import flightbooking.shared.exception.FlightNotFoundException;
import flightbooking.flight.domain.Flight;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class FlightService {
    @Autowired
    private FlightRepository flightRepository;
    @Autowired
    private SeatService seatService;
    @Autowired
    private FlightMapper mapper;

    public Flight createFlight(Flight flight) {
        if (flight == null) {
            throw new FlightNotFoundException("Flight cannot be null.");
        }
        Flight saved = flightRepository.save(flight);

        List<Seat> seats = seatService.createSeat(saved, saved.getTotalNumberOfSeats());
        saved.setSeats(seats);

        return flightRepository.save(saved);
    }

    @Transactional
    public List<FlightDTO> getAllFlights() {
        List<Flight> flights = flightRepository.findAll();
        return mapper.dtoList(flights);
    }

    public Flight getFlightById(Long flightId) {
        return flightRepository.findById(flightId)
                .orElseThrow(() -> new FlightNotFoundException("Flight with ID " + flightId + " not found"));
    }

    @Transactional
    public List<FlightDTO> getAvailableFlights(String from, String to, LocalDate date, int numOfSeats) {
        Specification<Flight> spec = Specification
                .where(FlightSpecification.hasDepartureCity(from))
                .and(FlightSpecification.hasDestinationCity(to))
                .and(FlightSpecification.hasDepartureTime(date));

        Specification<Flight> allSpec = spec.and(FlightSpecification.hasAvailableSeats(numOfSeats));
        List<Flight> availableFlights = flightRepository.findAll(allSpec);

        return mapper.dtoList(availableFlights);
    }

    public List<String> getDepartureCitySuggestions(String query) {
        return flightRepository.findDepartureCitiesByQuery(query);
    }

    public List<String> getDestinationCitySuggestions(String query) {
        return flightRepository.findDestinationCitiesByQuery(query);
    }

    public Flight updateFlight(Long flightId, Flight updatedFlight) {
        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new FlightNotFoundException("Flight with ID " + flightId + " not found."));

        flight.setDepartureCity(updatedFlight.getDepartureCity());
        flight.setDestinationCity(updatedFlight.getDestinationCity());
        flight.setDepartureTime(updatedFlight.getDepartureTime());
        flight.setDistance(updatedFlight.getDistance());
        flight.setDuration(updatedFlight.getDuration());
        flight.setAirlineCompany(updatedFlight.getAirlineCompany());
        flight.setPrice(updatedFlight.getPrice());
        flight.setSeats(updatedFlight.getSeats());

        return flightRepository.save(flight);
    }

    public void deleteFlight(Long flightId) {
        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new FlightNotFoundException("Flight with ID " + flightId + " not found."));
        flightRepository.delete(flight);
    }

    public List<Flight> getAvailableFlightsByRoute(String from, String to) {
        return flightRepository.findAll();
    }

    public List<Flight> findFlightsByRouteAndDate(String departureCity, String destinationCity, LocalDate flightDate) {
        return Optional.ofNullable(flightRepository.findAllByDepartureCityAndDestinationCityOnDate(departureCity, destinationCity, flightDate))
                .filter(flights -> !flights.isEmpty())
                .orElseThrow(() -> new FlightNotFoundException("No flights found for the given date and route."));
    }
}

