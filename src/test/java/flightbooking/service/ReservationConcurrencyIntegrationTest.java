package flightbooking.service;

import flightbooking.reservation.dto.PassengerDTO;
import flightbooking.reservation.dto.ReservationDTO;
import flightbooking.reservation.app.PendingReservationService;
import flightbooking.reservation.app.ReservationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.*;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class ReservationConcurrencyIntegrationTest {

    @Autowired
    private PendingReservationService pendingReservationService;

    @Autowired
    private ReservationService reservationService;

    private final Long flightId = 1L;

    @Test
    public void testConcurrentReservationsWithRetries() throws InterruptedException {
        int threads = 2;
        int maxRetries = 1;

        ExecutorService executor = Executors.newFixedThreadPool(threads);
        List<Future<String>> results = new ArrayList<>();

        for (int i = 1; i <= threads; i++) {
            final int userId = i;
            results.add(executor.submit(() -> {
                    try {
                        UUID pendingId = pendingReservationService.startPendingReservation(flightId, 1);

                        ReservationDTO dto = ReservationDTO.builder()
                                .flightId(flightId)
                                .email("test" + userId + "@example.com")
                                .phone("+40740101010")
                                .numOfSeats(1)
                                .pendingReservationId(pendingId)
                                .passengers(List.of(new PassengerDTO("Test", "User" + userId)))
                                .build();

                        reservationService.createReservation(dto);
                        return "User " + userId + ": SUCCESS";
                    } catch (Exception e) {
                        return "User " + userId + ": FAILED " + e.getMessage();
                    }
            }));
        }

        executor.shutdown();
        //executor.awaitTermination(15, TimeUnit.SECONDS);

        int success = 0;
        int failed = 0;

        for (Future<String> result : results) {
            try {
                String outcome = result.get();
                System.out.println(outcome);
                if (outcome.contains("SUCCESS")) success++;
                else failed++;
            } catch (Exception e) {
                System.out.println("Unexpected exception: " + e.getMessage());
                failed++;
            }
        }

        System.out.println("Rezervări reușite: " + success);
        System.out.println("Rezervări eșuate: " + failed);

        assertTrue(success <= maxRetries);
    }
}
