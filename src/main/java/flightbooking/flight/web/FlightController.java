package flightbooking.flight.web;

import flightbooking.flight.dto.FlightDTO;
import flightbooking.flight.dto.FlightSearchRequest;
import flightbooking.shared.exception.FlightNotFoundException;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import flightbooking.flight.domain.Flight;
import flightbooking.flight.app.FlightService;
import flightbooking.shared.mapper.FlightMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/flights")
public class FlightController {
    @Autowired
    private FlightService flightService;
    @Autowired
    private FlightMapper mapper;


    @GetMapping
    public ResponseEntity<List<FlightDTO>> getAllFlights() {
        List<FlightDTO> flights = flightService.getAllFlights();
        return ResponseEntity.ok(flights);
    }

    @PostMapping("/search")
    public ResponseEntity<List<FlightDTO>> searchFlights(@Valid @RequestBody FlightSearchRequest req) {
        List<FlightDTO> flightDTOS = flightService.getAvailableFlights(req.getFrom(), req.getTo(), req.getDate(), req.getSeats());
        return ResponseEntity.ok(flightDTOS);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FlightDTO> getFlightById(@PathVariable  Long id) {
        Flight flight = flightService.getFlightById(id);
        return ResponseEntity.ok(mapper.convertToDTO(flight));
    }

    @GetMapping(value = "/suggestions/departure", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<String>> getDepartureCitySuggestions(@RequestParam String query) {
        List<String> suggestions = flightService.getDepartureCitySuggestions(query);
        return ResponseEntity.ok(suggestions);
    }

    @GetMapping(value = "/suggestions/destination", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<String>> getDestinationCitySuggestions(@RequestParam String query) {
        List<String> suggestions = flightService.getDestinationCitySuggestions(query);
        return ResponseEntity.ok(suggestions);
    }
}



