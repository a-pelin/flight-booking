package flightbooking.management.web;

import flightbooking.flight.dto.FlightDTO;
import flightbooking.reporting.dto.DailyReservationStatDTO;
import flightbooking.reporting.dto.RouteStatsDTO;
import flightbooking.reservation.dto.ReservationDTO;
import flightbooking.user.dto.UserBasicDTO;
import flightbooking.user.dto.UserDTO;
import flightbooking.shared.mapper.ReservationMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import flightbooking.flight.domain.Flight;
import flightbooking.reservation.details.ReservationDetailsDTO;
import flightbooking.management.app.ManagementService;
import flightbooking.reporting.app.StatisticsService;
import flightbooking.user.app.UserService;
import flightbooking.shared.mapper.FlightMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class ManagementController {
    @Autowired
    private ManagementService adminService;
    @Autowired
    private UserService userService;
    @Autowired
    private FlightMapper flightMapper;
    @Autowired
    private ReservationMapper reservationMapper;
    @Autowired
    private StatisticsService statisticsService;


    @PostMapping("/flights/add")
    public ResponseEntity<FlightDTO> createFlight(@RequestBody @Valid FlightDTO flightDTO) {
        Flight flight = flightMapper.convertToEntity(flightDTO);
        flight = adminService.addFlight(flight);
        return ResponseEntity.status(HttpStatus.CREATED).body(flightMapper.convertToDTO(flight));
    }

    @GetMapping("/flights")
    public ResponseEntity<List<FlightDTO>> getAllFlights() {
        List<FlightDTO> flights = adminService.getAllFlights();
        return ResponseEntity.ok(flights);
    }

    @GetMapping("/flights/id/{id}")
    public ResponseEntity<FlightDTO> getFlightById(@PathVariable Long id) {
        FlightDTO flights = adminService.getFlightById(id);
        return ResponseEntity.ok(flights);
    }

    @DeleteMapping("/flights/{id}")
    public ResponseEntity<Void> deleteFlightById(@Valid @PathVariable Long id) {
        adminService.deleteFlight(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/reservations/full")
    public ResponseEntity<List<ReservationDetailsDTO>> getAllReservationsWithDetails() {
        List<ReservationDetailsDTO> reservations = adminService.getAllReservationsWithDetails();
        reservations.forEach(System.out::println);

        return ResponseEntity.ok(reservations);
    }

    @GetMapping("/reservations")
    public ResponseEntity<List<ReservationDTO>> getAllReservations() {
        List<ReservationDTO> reservations = adminService.getAllReservations();
        return ResponseEntity.ok(reservations);
    }

    @GetMapping("/reservations/id/{id}")
    @Transactional
    public ResponseEntity<ReservationDetailsDTO> getReservationById(@PathVariable Long id) {
        ReservationDetailsDTO reservation = adminService.getReservationById(id);
        return ResponseEntity.ok(reservation);
    }

    @GetMapping("/reservations/user-id/{id}")
    @Transactional
    public ResponseEntity<List<ReservationDetailsDTO>> getReservationsByUserId(@PathVariable Long id) {
        List<ReservationDetailsDTO> reservation = adminService.getReservationsByUserId(id);
        return ResponseEntity.ok(reservation);
    }

    @GetMapping("/reservations/flight/{flightId}")
    public ResponseEntity<List<ReservationDetailsDTO>> getReservationsByFlightId(@PathVariable Long flightId) {
        return ResponseEntity.ok(adminService.getReservationByFlightId(flightId));
    }

    @GetMapping("reservations/email/{email}")
    public ResponseEntity<List<ReservationDTO>> getReservationByEmail(@PathVariable @Email String email) {
        return ResponseEntity.ok(adminService.getReservationByEmail(email));
    }

    @DeleteMapping("reservations/{id}")
    public ResponseEntity<Void> deleteReservationById(@PathVariable Long id) {
        adminService.deleteReservation(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/promote/{userId}")
    public ResponseEntity<?> promoteToAdmin(@PathVariable Long userId) {
        return ResponseEntity.ok(adminService.promoteUserToAdmin(userId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FlightDTO> updateFlight(@PathVariable Long id, @Valid @RequestBody FlightDTO flightDTO) {
        Flight flight = flightMapper.convertToEntity(flightDTO);
        flight = adminService.updateFlightById(id, flight);
        return ResponseEntity.ok(flightMapper.convertToDTO(flight));
    }

    @GetMapping("/users/id/{id}")
    public ResponseEntity<UserDTO> getUserById(@PathVariable Long id) {
        UserDTO userDTO = userService.getUserById(id);
        return ResponseEntity.ok(userDTO);
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserDTO>> getAllUsers() {
        List<UserDTO> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/users/search-by-name")
    public List<UserBasicDTO> searchUsers(@RequestParam String firstName, @RequestParam String lastName) {
        return userService.getAllUsersByName(firstName, lastName);
    }

    @GetMapping("/users/email/{email}")
    public ResponseEntity<UserDTO> getUserByEmail(@PathVariable String email) {
        UserDTO userDTO = userService.getUserByEmail(email);
        return ResponseEntity.ok(userDTO);
    }

    @DeleteMapping("/users/delete/{id}")
    public ResponseEntity<Void> deleteUserById(@PathVariable Long id) {
        userService.deleteUserById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/statistics/monthly-reservations")
    public ResponseEntity<List<DailyReservationStatDTO>> getMonthlyReservations() {
        return ResponseEntity.ok(statisticsService.getLast30DaysStats());
    }

    @GetMapping("/statistics/top-destinations")
    public ResponseEntity<List<RouteStatsDTO>> getTopDestinations(@RequestParam(name = "range", defaultValue = "30d") String range) {
        return ResponseEntity.ok(statisticsService.findTopRoutes(range));
    }

    @GetMapping("/users/suggestions/firstName")
    public ResponseEntity<List<String>> getFirstNameSuggestions(@RequestParam String query) {
        return ResponseEntity.ok(userService.getFirstNameSuggestions(query));
    }

    @GetMapping("/users/suggestions/lastName")
    public ResponseEntity<List<String>> getLastNameSuggestions(@RequestParam String query) {
        return ResponseEntity.ok(userService.getLastNameSuggestions(query));
    }
}
