package flightbooking.reporting.app;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import flightbooking.payment.domain.PaymentStatus;
import flightbooking.reservation.domain.ReservationStatus;
import flightbooking.auth.domain.RoleEnum;
import flightbooking.flight.domain.Flight;
import flightbooking.reservation.domain.Passenger;
import flightbooking.reservation.domain.PendingReservation;
import flightbooking.reservation.domain.Reservation;
import flightbooking.reservation.domain.Seat;
import flightbooking.user.domain.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@Profile({"h2", "dev", "test"})
public class CsvImportService {

    private static final Logger log = LoggerFactory.getLogger(CsvImportService.class);

    private static final DateTimeFormatter ISO_DATE_TIME_FORMATTER = DateTimeFormatter.ISO_DATE_TIME;
    private static final ZoneId ZONE_ID = ZoneId.of("Europe/Bucharest");

    @PersistenceContext
    private EntityManager entityManager;

    @Transactional
    public void importFlights(String csvPath) { try (var in = new FileInputStream(csvPath)) { importFlights(in); } catch (IOException e) { throw wrap("zborurilor", e); } }

    @Transactional
    public void importReservations(String csvPath) { try (var in = new FileInputStream(csvPath)) { importReservations(in); } catch (IOException e) { throw wrap("rezervărilor", e); } }

    @Transactional
    public void importSeats(String csvPath) { try (var in = new FileInputStream(csvPath)) { importSeats(in); } catch (IOException e) { throw wrap("scaunelor", e); } }

    @Transactional
    public void importUsers(String csvPath) { try (var in = new FileInputStream(csvPath)) { importUsers(in); } catch (IOException e) { throw wrap("utilizatorilor", e); } }

    @Transactional
    public void importReservationPassengers(String csvPath) { try (var in = new FileInputStream(csvPath)) { importReservationPassengers(in); } catch (IOException e) { throw wrap("pasagerilor", e); } }

    @Transactional
    public void importUserBookingHistory(String csvPath) { try (var in = new FileInputStream(csvPath)) { importUserBookingHistory(in); } catch (IOException e) { throw wrap("UserBookingHistory", e); } }


    @Transactional
    public void importFlights(InputStream in) {
        int count = 0;
        try (var reader = new CSVReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String[] row;
            reader.readNext();
            while ((row = reader.readNext()) != null) {
                ZonedDateTime departure = ZonedDateTime.parse(row[3], ISO_DATE_TIME_FORMATTER);

                Flight flight = Flight.builder()
                        .flightNo(row[0])
                        .departureCity(row[1])
                        .destinationCity(row[2])
                        .departureTime(departure)
                        .distance(Integer.parseInt(row[4]))
                        .duration(Long.parseLong(row[5]))
                        .airlineCompany(row[6])
                        .price(Float.parseFloat(row[7]))
                        .totalNumberOfSeats(Integer.parseInt(row[8]))
                        .numberOfAvailableSeats(Integer.parseInt(row[9]))
                        .build();

                entityManager.merge(flight);
                if (++count % 100 == 0) batch();
            }
            batch();
            log.info("Import zboruri: {} înregistrări", count);
        } catch (Exception e) {
            throw wrap("zborurilor", e);
        }
    }

    @Transactional
    public void importReservations(InputStream in) {
        int count = 0;
        try (var reader = new CSVReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String[] row;
            reader.readNext();
            while ((row = reader.readNext()) != null) {
                Long flightId = Long.parseLong(row[1]);
                Flight flightRef = entityManager.getReference(Flight.class, flightId);

                User user = null;
                if (notBlank(row[2])) {
                    Long userId = Long.parseLong(row[2]);
                    user = entityManager.getReference(User.class, userId);
                }

                Reservation reservation = Reservation.builder()
                        .reservationId(Long.parseLong(row[0].trim()))
                        .flight(flightRef)
                        .user(user)
                        .email(row[3])
                        .phone(row[4])
                        .numOfSeats(Integer.parseInt(row[5].trim()))
                        .reservationTime(Instant.ofEpochMilli(Long.parseLong(row[6])).atZone(ZONE_ID).toLocalDateTime())
                        .expirationTime(Instant.ofEpochMilli(Long.parseLong(row[7])).atZone(ZONE_ID).toLocalDateTime())
                        .reservationStatus(ReservationStatus.valueOf(row[8].trim().toUpperCase()))
                        .paymentStatus(PaymentStatus.valueOf(row[9].trim().toUpperCase()))
                        .build();

                entityManager.merge(reservation);
                if (++count % 10 == 0) batch();
            }
            batch();
            log.info("Import rezervări: {} înregistrări", count);
        } catch (CsvValidationException | IOException e) {
            throw wrap("rezervărilor", e);
        }
    }

    @Transactional
    public void importSeats(InputStream in) {
        int count = 0;
        try (var reader = new CSVReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String[] row;
            reader.readNext();
            while ((row = reader.readNext()) != null) {
                Long seatId = Long.parseLong(row[0]);
                Long flightId = Long.parseLong(row[1]);
                String seatNumber = row[2];
                boolean isAvailable = Boolean.parseBoolean(row[3]);

                Long reservationId = parseNullableLong(row[4]);
                UUID pendingReservationId = parseNullableUUID(row[5]);
                int version = Integer.parseInt(row[6]);

                Flight flightProxy = entityManager.getReference(Flight.class, flightId);

                Reservation reservation = null;
                if (reservationId != null) {
                    reservation = entityManager.find(Reservation.class, reservationId);
                    if (reservation == null) {
                        throw new IllegalArgumentException("Reservation cu ID " + reservationId + " nu a fost găsită.");
                    }
                }

                PendingReservation pendingReservation = null;
                if (pendingReservationId != null) {
                    pendingReservation = entityManager.find(PendingReservation.class, pendingReservationId);
                    if (pendingReservation == null) {
                        throw new IllegalArgumentException("PendingReservation cu UUID " + pendingReservationId + " nu a fost găsită.");
                    }
                }

                Seat seat = Seat.builder()
                        .seatId(seatId)
                        .flight(flightProxy)
                        .seatNumber(seatNumber)
                        .isAvailable(isAvailable)
                        .reservation(reservation)
                        .pendingReservation(pendingReservation)
                        .version(version)
                        .build();

                entityManager.merge(seat);
                if (++count % 100 == 0) batch();
            }
            batch();
            log.info("Import scaune: {} înregistrări", count);
        } catch (Exception e) {
            throw wrap("scaunelor", e);
        }
    }

    @Transactional
    public void importUsers(InputStream in) {
        int count = 0;
        try (var reader = new CSVReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String[] row;
            reader.readNext();
            while ((row = reader.readNext()) != null) {
                User user = User.builder()
                        .userId(Long.parseLong(row[0]))
                        .firstName(row[1])
                        .lastName(row[2])
                        .email(row[3])
                        .phone(row[4])
                        .role(RoleEnum.valueOf(row[5]))
                        .password(row[6])
                        .build();

                entityManager.merge(user);
                if (++count % 10 == 0) batch();
            }
            batch();
            log.info("Import utilizatori: {} înregistrări", count);
        } catch (CsvValidationException | IOException e) {
            throw wrap("utilizatorilor", e);
        }
    }

    @Transactional
    public void importReservationPassengers(InputStream in) {
        int count = 0;
        try (var reader = new CSVReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String[] row;
            reader.readNext();
            while ((row = reader.readNext()) != null) {
                Long reservationId = Long.parseLong(row[0]);
                Reservation reservation = entityManager.find(Reservation.class, reservationId);
                if (reservation == null) {
                    log.warn("Rezervare inexistentă cu ID: {}", reservationId);
                    continue;
                }

                Passenger passenger = Passenger.builder()
                        .firstName(row[1])
                        .lastName(row[2])
                        .build();

                if (reservation.getPassengers() == null) {
                    reservation.setPassengers(new ArrayList<>());
                }
                reservation.getPassengers().add(passenger);

                entityManager.merge(reservation);
                if (++count % 100 == 0) batch();
            }
            batch();
            log.info("Import pasageri: {} adăugați în rezervări", count);
        } catch (Exception e) {
            throw wrap("pasagerilor", e);
        }
    }

    @Transactional
    public void importUserBookingHistory(InputStream in) {
        int count = 0;
        try (var reader = new CSVReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String[] row;
            reader.readNext();
            while ((row = reader.readNext()) != null) {
                Long userBookingHistoryId = Long.parseLong(row[0]);
                Long userId = Long.parseLong(row[1]);
                String firstName = row[2];
                String lastName = row[3];
                String email = row[4];
                String phone = row[5];
                Long reservationId = isNullOrEmpty(row[6]) ? null : Long.parseLong(row[6]);

                List<Passenger> passengers = new ArrayList<>();
                if (notBlank(row[7])) {
                    String[] passengerNames = row[7].split(",");
                    for (String fullName : passengerNames) {
                        String[] parts = fullName.trim().split(" ");
                        String pFirst = parts.length > 0 ? parts[0] : "";
                        String pLast = parts.length > 1 ? parts[1] : "";
                        passengers.add(Passenger.builder().firstName(pFirst).lastName(pLast).build());
                    }
                }

                int numOfSeats = Integer.parseInt(row[8]);

                List<String> seats = new ArrayList<>();
                if (notBlank(row[9])) {
                    seats = Arrays.asList(row[9].split(","));
                }

                ReservationStatus reservationStatus = ReservationStatus.valueOf(row[10]);
                PaymentStatus paymentStatus = PaymentStatus.valueOf(row[11]);
                String flightNo = row[12];
                String airlineCompany = row[13];
                String departureCity = row[14];
                String destinationCity = row[15];
                LocalDateTime departureTime = LocalDateTime.parse(row[16]);
                float price = Float.parseFloat(row[17]);
                float estimatedTotalPrice = Float.parseFloat(row[18]);

                var ubh = flightbooking.reporting.domain.UserBookingHistory.builder()
                        .userBookingHistoryId(userBookingHistoryId)
                        .userId(userId)
                        .firstName(firstName)
                        .lastName(lastName)
                        .email(email)
                        .phone(phone)
                        .reservationId(reservationId)
                        .passengers(passengers)
                        .numOfSeats(numOfSeats)
                        .seats(seats)
                        .reservationStatus(reservationStatus)
                        .paymentStatus(paymentStatus)
                        .flightNo(flightNo)
                        .airlineCompany(airlineCompany)
                        .departureCity(departureCity)
                        .destinationCity(destinationCity)
                        .departureTime(departureTime)
                        .price(price)
                        .estimatedTotalPrice(estimatedTotalPrice)
                        .build();

                entityManager.merge(ubh);
                if (++count % 100 == 0) batch();
            }
            batch();
            log.info("Import UserBookingHistory: {} înregistrări", count);
        } catch (Exception e) {
            throw wrap("UserBookingHistory", e);
        }
    }


    private void batch() {
        entityManager.flush();
        entityManager.clear();
    }

    private static boolean notBlank(String s) {
        return s != null && !s.trim().isEmpty() && !"null".equalsIgnoreCase(s.trim());
    }

    private static boolean isNullOrEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static Long parseNullableLong(String s) {
        return notBlank(s) ? Long.parseLong(s.trim()) : null;
    }

    private static UUID parseNullableUUID(String s) {
        return notBlank(s) ? UUID.fromString(s.trim()) : null;
    }

    private static RuntimeException wrap(String ce, Exception e) {
        return new RuntimeException("Eroare la importul " + ce + " din CSV", e);
    }
}
