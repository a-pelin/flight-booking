package flightbooking.reservation.app;

import flightbooking.reservation.domain.PendingReservation;
import flightbooking.flight.app.FlightService;
import jakarta.persistence.OptimisticLockException;
import flightbooking.flight.domain.Flight;
import flightbooking.reservation.domain.Seat;
import flightbooking.shared.exception.PendingReservationException;
import flightbooking.reservation.domain.PendingReservationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class PendingReservationService {
    @Autowired
    private PendingReservationRepository pendingReservationRepository;
    @Autowired
    private FlightService flightService;


    @Transactional
    public UUID startPendingReservation(Long flightId, int numOfSeats) {
        final int MAX_RETRIES = 3;
        int attempt = 0;

        while (attempt < MAX_RETRIES) {
            try {
                Flight flight = flightService.getFlightById(flightId);

                if (flight.getNumberOfAvailableSeats() < numOfSeats) {
                    throw new PendingReservationException("Not enough seats available for reservation.");
                }

                List<Seat> availableSeats = flight.getSeats().stream()
                        .filter(seat -> seat.isAvailable() && seat.getHeldUntil() == null)
                        .limit(numOfSeats)
                        .toList();

                if (availableSeats.size() < numOfSeats) {
                    throw new PendingReservationException("Not enough seats available for reservation.");
                }

                long holdTime = System.currentTimeMillis() + 2 * 60 * 1000;
                availableSeats.forEach(seat -> {
                    seat.setAvailable(false);
                    seat.setHeldUntil(holdTime);
                });

                PendingReservation pending = new PendingReservation();
                pending.setFlight(flight);
                pending.setNumOfSeats(numOfSeats);
                pending.setCreatedAt(System.currentTimeMillis());
                pending.setExpiresAt(holdTime);
                pending.setSeats(new ArrayList<>());

                availableSeats.forEach(seat -> {
                    seat.setPendingReservation(pending);
                    pending.getSeats().add(seat);
                });

                pendingReservationRepository.save(pending);

                return pending.getPendingReservationId();
            } catch (OptimisticLockException e) {
                attempt++;
                if (attempt >= MAX_RETRIES) {
                    throw new PendingReservationException("Conflict de concurență: rezervarea nu a putut fi efectuată după " + MAX_RETRIES + " încercări.");
                }
                try {
                    Thread.sleep(100);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new PendingReservationException("Thread întrerupt în timpul retry-ului.");
                }
            }
        }

        throw new PendingReservationException("Rezervarea nu a putut fi finalizată.");
    }

    public PendingReservation getPendingReservation(UUID id) {
        return pendingReservationRepository.findById(id)
                .orElseThrow(() -> new PendingReservationException("Session expired or invalid."));
    }

    public List<PendingReservation> getPendingReservations() {
        List<PendingReservation> pendingReservations = pendingReservationRepository.findAll();

        if (pendingReservations.isEmpty()) {
            throw new PendingReservationException("Pending reservations not found.");
        }
        return pendingReservations;
    }

    public void deletePendingReservation(UUID id) {
        PendingReservation pending = pendingReservationRepository.findWithSeatsByPendingReservationId(id)
                        .orElseThrow(() -> new PendingReservationException("Pending reservation with id + " + id + " not found"));
        pendingReservationRepository.delete(pending);
    }

    @Transactional
    @Scheduled(fixedRate = 60000)
    public void expirePendingReservation() {
        Long now = System.currentTimeMillis();
        List<PendingReservation> expired = pendingReservationRepository.findByExpiresAtBefore(now);

        expired.forEach(pending -> {
            pending.getSeats().forEach((seat -> {
                seat.setAvailable(true);
                seat.setHeldUntil(null);
            }));

            pendingReservationRepository.delete(pending);
        });
    }
}
