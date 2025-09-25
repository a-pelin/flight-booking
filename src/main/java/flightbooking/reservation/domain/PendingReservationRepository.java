package flightbooking.reservation.domain;

import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PendingReservationRepository extends JpaRepository<PendingReservation, UUID> {
    @EntityGraph(attributePaths = "seats")
    @NotNull
    Optional<PendingReservation> findWithSeatsByPendingReservationId(@NotNull UUID uuid);

    List<PendingReservation> findByExpiresAtBefore(Long currentTime);
}
