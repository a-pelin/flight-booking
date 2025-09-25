package flightbooking.reservation.web;

import flightbooking.reservation.dto.ReservationDTO;
import flightbooking.shared.mapper.ReservationMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import flightbooking.reservation.domain.Reservation;
import flightbooking.reporting.domain.UserBookingHistory;
import flightbooking.reservation.app.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reservations")
public class ReservationController {
    @Autowired
    private ReservationService reservationService;
    @Autowired
    private ReservationMapper mapper;

    @PostMapping
    public ResponseEntity<ReservationDTO> createReservation(@Valid @RequestBody ReservationDTO dto) {
        ReservationDTO reservationDTO = reservationService.createReservation(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(reservationDTO);
    }

    @PostMapping("/confirm")
    public ResponseEntity<ReservationDTO> confirmReservation(@RequestParam Long reservationId) {
        Reservation reservation = reservationService.payForReservation(reservationId);
        return ResponseEntity.ok().body(
                mapper.convertToDTO(reservation)
        );
    }

    @PutMapping("/payment/{id}")
    public ResponseEntity<ReservationDTO> payForReservation(@PathVariable Long id) {
        Reservation r = reservationService.payForReservation(id);
        return ResponseEntity.ok(mapper.convertToDTO(r));
    }

    @PutMapping("/cancel/{id}")
    public ResponseEntity<ReservationDTO> cancelReservation(@PathVariable Long id) {
        Reservation r = reservationService.cancelReservation(id);
        return ResponseEntity.ok(mapper.convertToDTO(r));
    }

    @GetMapping("/{id}")
    @Transactional
    public ResponseEntity<ReservationDTO> getReservationById(@PathVariable Long id) {
        Reservation reservation = reservationService.getReservationById(id);
        return ResponseEntity.ok(mapper.convertToDTO(reservation));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<UserBookingHistory>> getReservationsForUser(@PathVariable Long userId) {
        return ResponseEntity.ok(reservationService.getReservationsForUser(userId));
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<List<ReservationDTO>> getReservationByEmail(@PathVariable @Email String email) {
        List<Reservation> reservations = reservationService.getReservationByEmail(email);
        return ResponseEntity.ok(mapper.dtoList(reservations));
    }
}
