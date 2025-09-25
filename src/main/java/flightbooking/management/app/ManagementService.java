package flightbooking.management.app;

import flightbooking.auth.domain.RoleEnum;
import flightbooking.reservation.domain.Reservation;
import flightbooking.flight.app.FlightService;
import flightbooking.reservation.app.ReservationService;
import flightbooking.user.domain.User;
import flightbooking.flight.dto.FlightDTO;
import flightbooking.reservation.dto.ReservationDTO;
import flightbooking.user.domain.UserRepository;
import flightbooking.reservation.details.ReservationDetailsDTO;
import flightbooking.shared.mapper.FlightMapper;
import flightbooking.shared.mapper.ReservationMapper;
import flightbooking.flight.domain.Flight;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ManagementService {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private FlightService flightService;
    @Autowired
    private ReservationService reservationService;
    @Autowired
    private ReservationMapper reservationMapper;
    @Autowired
    private FlightMapper flightMapper;


    public Flight addFlight(Flight flight) {
        return flightService.createFlight(flight);
    }

    public List<FlightDTO> getAllFlights() {
        return flightService.getAllFlights();
    }

    public FlightDTO getFlightById(Long flightId) {
        return flightMapper.convertToDTO(flightService.getFlightById(flightId));
    }

    public void deleteFlight(Long id) {
        flightService.deleteFlight(id);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public List<ReservationDTO> getAllReservations() {
        return reservationService.getAllReservations();
    }

    public List<ReservationDetailsDTO> getAllReservationsWithDetails() {
        return reservationService.getAllReservationsWithDetails();
    }

    public ReservationDetailsDTO getReservationById(Long reservationId) {
        return reservationService.getReservationDetailById(reservationId);
    }

    public List<ReservationDetailsDTO> getReservationsByUserId(Long userId) {
        return reservationService.getReservationsByUserId(userId);
    }

    public List<ReservationDTO> getReservationByEmail(String email) {
        List<Reservation> reservations = reservationService.getReservationByEmail(email);

        return reservationMapper.dtoList(reservations);
    }

    public List<ReservationDetailsDTO> getReservationByFlightId(Long flightId) {
        return reservationService.getReservationsByFlightId(flightId);
    }

    public Flight updateFlightById(Long id, Flight updatedFlight) {
        return flightService.updateFlight(id, updatedFlight);
    }

    public void deleteReservation(Long id) {
        reservationService.deleteReservationById(id);
    }

    public String promoteUserToAdmin(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("User with ID: " + userId + " not found."));

        user.setRole(RoleEnum.ADMIN);
        userRepository.save(user);
        return "User promoted to ADMIN";
    }
}
