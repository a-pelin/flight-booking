package flightbooking.reporting.app;

import flightbooking.reporting.dto.DailyReservationStatDTO;
import flightbooking.reporting.dto.RouteStatsDTO;
import flightbooking.reservation.domain.ReservationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class StatisticsService {
    @Autowired
    private ReservationRepository reservationRepository;

    public List<DailyReservationStatDTO> getLast30DaysStats() {
        LocalDateTime startDate = LocalDateTime.now().minusDays(30);
        List<Object[]> result = reservationRepository.countReservationByDay(startDate);


        return result.stream()
                .map(obj -> new DailyReservationStatDTO(
                        ((java.sql.Date) obj[0]).toLocalDate(),
                        (Long) obj[1]
                )).collect(Collectors.toList());
    }

    public List<RouteStatsDTO> findTopRoutes(String range) {
        LocalDateTime now = LocalDateTime.now();

        LocalDateTime startDate = switch (range) {
            case "90d" -> now.minusDays(90);
            case "180d" -> now.minusDays(180);
            case "365d" -> now.minusDays(365);
            default -> now.minusDays(30);
        };

        return reservationRepository.findTopRoutes(startDate);
    }
}
