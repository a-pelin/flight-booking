package flightbooking.reservation.web;

import flightbooking.reservation.domain.PendingReservation;
import flightbooking.reservation.dto.PendingReservationDTO;
import flightbooking.shared.mapper.PendingReservationMapper;
import flightbooking.reservation.app.PendingReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/reservations/pending")
public class PendingReservationController {
    @Autowired
    private PendingReservationService pendingReservationService;
    @Autowired
    private PendingReservationMapper mapper;

    @PostMapping("/{flightId}/{numSeats}")
    public ResponseEntity<UUID> startPendingReservation(@PathVariable Long flightId,@PathVariable int numSeats) {
        UUID uuid = pendingReservationService.startPendingReservation(flightId, numSeats);
        return ResponseEntity.ok(uuid);
    }

    @GetMapping
    public ResponseEntity<List<PendingReservationDTO>> getPendingReservationsUUID() {
        List<PendingReservation> pendingReservations = pendingReservationService.getPendingReservations();
        return ResponseEntity.ok(mapper.dtoList(pendingReservations));
    }
}
