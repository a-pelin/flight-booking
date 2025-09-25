package flightbooking.repository;

import flightbooking.reporting.domain.UserBookingHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserBookingHistoryRepository extends JpaRepository<UserBookingHistory, Long> {
    List<UserBookingHistory> findAllByUserId(Long userId);
}
