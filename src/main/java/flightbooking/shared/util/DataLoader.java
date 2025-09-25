package flightbooking.shared.util;

import flightbooking.reporting.app.CsvImportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

@Component
@Profile({"h2", "dev", "test"})
public class DataLoader {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    private final CsvImportService csv;

    public DataLoader(CsvImportService csv) {
        this.csv = csv;
    }

    public void importAll() throws Exception {
        log.info("Import CSV test data.");
        Map<String, Consumer<InputStream>> tasks = new LinkedHashMap<>();
        tasks.put("data/flights.csv", csv::importFlights);
        tasks.put("data/users.csv", csv::importUsers);
        tasks.put("data/reservations.csv", csv::importReservations);
        tasks.put("data/seats.csv", csv::importSeats);
        tasks.put("data/reservation_passengers.csv", csv::importReservationPassengers);
        tasks.put("data/userBookingHistory.csv", csv::importUserBookingHistory);

        for (var entry : tasks.entrySet()) {
            loadFromClasspath(entry.getKey(), entry.getValue());
        }
        log.info("Import CSV finalizat.");
    }

    private void loadFromClasspath(String path, Consumer<InputStream> consumer) throws Exception {
        var resource = new ClassPathResource(path);
        if (!resource.exists()) {
            log.warn("Missing CSV: {}", path);
            return;
        }
        try (var in = resource.getInputStream()) {
            consumer.accept(in);
            log.info("Imported: {}", path);
        }
    }
}
