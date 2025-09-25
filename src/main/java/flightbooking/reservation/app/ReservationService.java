package flightbooking.reservation.app;

import flightbooking.payment.domain.PaymentStatus;
import flightbooking.reservation.domain.ReservationStatus;
import flightbooking.reporting.domain.UserBookingHistory;
import flightbooking.reservation.details.*;
import flightbooking.reservation.dto.ReservationDTO;
import flightbooking.shared.exception.FlightNotFoundException;
import flightbooking.shared.exception.InvalidEmailFormatException;
import flightbooking.shared.exception.ReservationAlreadyPaidException;
import flightbooking.shared.exception.ReservationNotFoundException;
import flightbooking.flight.app.FlightService;
import flightbooking.flight.domain.Flight;
import flightbooking.reservation.domain.PendingReservation;
import flightbooking.reservation.domain.Reservation;
import flightbooking.reservation.domain.Seat;
import flightbooking.payment.app.PaymentService;
import flightbooking.user.domain.User;
import flightbooking.shared.mapper.ReservationMapper;
import jakarta.persistence.EntityManager;
import flightbooking.reservation.domain.ReservationRepository;
import flightbooking.repository.UserBookingHistoryRepository;
import flightbooking.user.domain.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class ReservationService {
    @Autowired private PendingReservationService pendingReservationService;
    @Autowired private ReservationRepository reservationRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private FlightService flightService;
    @Autowired private EntityManager entityManager;
    @Autowired private PaymentService paymentService;
    @Autowired private ReservationMapper mapper;
    @Autowired private UserBookingHistoryRepository userBookingHistoryRepository;


    @Transactional
    public ReservationDTO createReservation(ReservationDTO dto) {
        PendingReservation pending = pendingReservationService.getPendingReservation(dto.getPendingReservationId());
        Flight flight = flightService.getFlightById(dto.getFlightId());

        User user = null;
        if (dto.getUserId() != null) {
            user = userRepository.findById(dto.getUserId())
                    .orElseThrow(() -> new FlightNotFoundException("User not found."));
        }

        Reservation reservation = mapper.convertToEntity(dto);
        reservation.setFlight(flight);
        reservation.setUser(user);
        reservation.setReservationStatus(ReservationStatus.PENDING);
        reservation.setPaymentStatus(PaymentStatus.UNPAID);
        reservation.setReservationTime(LocalDateTime.now());
        reservation.setExpirationTime(reservation.getReservationTime().plusMinutes(2));
        reservation.setSeats(new ArrayList<>());

        Reservation savedReservation = reservationRepository.save(reservation);

        List<String> seatNumbers = new ArrayList<>();
        List<Seat> seats = pending.getSeats();
        for (Seat seat : seats) {
            seat.setHeldUntil(null);
            seat.setPendingReservation(null);
            seat.setReservation(savedReservation);

            seatNumbers.add(seat.getSeatNumber());
        }
        savedReservation.getSeats().addAll(seats);

        pendingReservationService.deletePendingReservation(pending.getPendingReservationId());

        flight.setNumberOfAvailableSeats(flight.getNumberOfAvailableSeats() - reservation.getNumOfSeats());

        if (user != null) {
            addUserReservationHistory(user, savedReservation, flight, seatNumbers);
        }
        return mapper.convertToDTO(savedReservation);
    }

    public void addUserReservationHistory(User user, Reservation reservation, Flight flight, List<String> seats) {
        UserBookingHistory userBookingHistory = UserBookingHistory.builder()
                .userId(user.getUserId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .reservationId(reservation.getReservationId())
                .numOfSeats(reservation.getNumOfSeats())
                .seats(new ArrayList<>(seats))
                .reservationStatus(reservation.getReservationStatus())
                .paymentStatus(reservation.getPaymentStatus())
                .passengers(new ArrayList<>(reservation.getPassengers()))
                .flightNo(flight.getFlightNo())
                .airlineCompany(flight.getAirlineCompany())
                .departureCity(flight.getDepartureCity())
                .destinationCity(flight.getDestinationCity())
                .departureTime(flight.getDepartureTime().toLocalDateTime())
                .price(flight.getPrice())
                .estimatedTotalPrice(flight.getPrice()*reservation.getNumOfSeats())
                .build();

        userBookingHistoryRepository.save(userBookingHistory);
    }

    @Transactional
    public Reservation payForReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ReservationNotFoundException("Reservation not fount."));

        if (reservation.getPaymentStatus().equals(PaymentStatus.PAID)) {
            throw new ReservationAlreadyPaidException("This reservation has already been paid.");
        }

        if (reservation.getPaymentStatus().equals(PaymentStatus.REFUNDED)) {
            throw new ReservationAlreadyPaidException("This reservation has already been refunded.");
        }

        reservation.setPaymentStatus(PaymentStatus.PAID);
        reservationRepository.save(reservation);

        confirmReservation(reservation.getReservationId());
        //sendConfirmationEmail(reservation);

        return reservation;
    }

    public Reservation confirmReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ReservationNotFoundException("Reservation not found"));

        if (reservation.getPaymentStatus().equals(PaymentStatus.PAID)) {
            reservation.setReservationStatus(ReservationStatus.CONFIRMED);
            reservationRepository.save(reservation);
        }
        return reservation;
    }

    public Reservation cancelReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ReservationNotFoundException("Reservation not found."));

        reservation.getFlight().setNumberOfAvailableSeats(
                reservation.getFlight().getNumberOfAvailableSeats() - reservation.getNumOfSeats());

        reservation.getSeats().forEach(seat -> {
            seat.setAvailable(true);
            seat.setHeldUntil(null);
        });

        if (reservation.getReservationStatus().equals(ReservationStatus.CONFIRMED)) {
            reservation.setPaymentStatus(PaymentStatus.REFUNDED);
        }

        reservation.setReservationStatus(ReservationStatus.CANCELED);
        return reservationRepository.save(reservation);
    }

    @Transactional
    public List<ReservationDTO> getAllReservations() {
        List<Reservation> reservations = reservationRepository.findAll();
        return mapper.dtoList(reservations);
    }

    public ReservationDetailsDTO getReservationDetailById(Long id) {
        List<FlatReservationRow> reservation = reservationRepository.findByReservationId(id);
        List<ReservationDetailsDTO> dto = mapFlatRowsToDTOs(reservation);

        return dto.get(0);
    }

    public Reservation getReservationById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ReservationNotFoundException("Reservation not found."));
    }

    public List<ReservationDetailsDTO> getReservationsByFlightId(Long flightId) {
        List<FlatReservationRow> reservations = reservationRepository.findAllByFlight_FlightId(flightId);
        return mapFlatRowsToDTOs(reservations);
    }

    public List<ReservationDetailsDTO> getReservationsByUserId(Long userId) {
        List<FlatReservationRow> reservations = reservationRepository.findAllByUser_UserId(userId);
        return mapFlatRowsToDTOs(reservations);
    }

    public List<Reservation> getReservationByEmail(String email) {
        if (!email.matches("^[a-zA-Z0-9._-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")) {
            throw new InvalidEmailFormatException("Email is invalid.");
        }

        List<Reservation> reservations = reservationRepository.findByEmail(email);
        if (reservations == null) {
            throw new ReservationNotFoundException("There are no reservations for this email.");
        }
        return reservations;
    }

    @Scheduled(fixedRate = 60000)
    @Transactional
    public void expireUnpaidReservations() {
        LocalDateTime time = LocalDateTime.now();
        List<Reservation> expiredReservations = reservationRepository
                .findAllByExpirationTimeBeforeAndReservationStatus(time, ReservationStatus.PENDING);

        for (Reservation reservation: expiredReservations) {
            reservation.getSeats().forEach(seat -> {
                seat.setAvailable(true);
                seat.setHeldUntil(null);
            });

            reservation.getFlight().setNumberOfAvailableSeats(
                    reservation.getFlight().getNumberOfAvailableSeats() + reservation.getNumOfSeats());

            reservation.setReservationStatus(ReservationStatus.CANCELED);
            //reservationRepository.delete(reservation);
        }
    }

    public void deleteReservationById(Long id) {
        Reservation r = reservationRepository.findById(id)
                .orElseThrow(() -> new ReservationNotFoundException("Reservation with ID " + id + " not found"));
        reservationRepository.delete(r);
    }

    public void markAsPaid(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("Rezervarea nu există"));

        reservation.setPaymentStatus(PaymentStatus.PAID);
        reservationRepository.save(reservation);
    }

    public ReservationDTO getReservationDTOById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ReservationNotFoundException("Reservation not found"));
        return mapper.convertToDTO(reservation);
    }

    @Transactional
    public List<UserBookingHistory> getReservationsForUser(Long userId) {
        return userBookingHistoryRepository.findAllByUserId(userId);
    }

    public List<ReservationDetailsDTO> getAllReservationsWithDetails() {
        List<FlatReservationRow> rows = reservationRepository.findAllReservationData();
        return mapFlatRowsToDTOs(rows);
    }

    private List<ReservationDetailsDTO> mapFlatRowsToDTOs(List<FlatReservationRow> rows) {
        Map<Long, ReservationDetailsDTO> grouped = new LinkedHashMap<>();

        for (FlatReservationRow row : rows) {
            grouped.computeIfAbsent(row.getReservationId(), id -> ReservationDetailsDTO.builder()
                    .reservationId(id)
                    .email(row.getEmail())
                    .phone(row.getPhone())
                    .numOfSeats(row.getNumOfSeats())
                    .reservationTime(row.getReservationTime())
                    .expirationTime(row.getExpirationTime())
                    .reservationStatus(row.getReservationStatus())
                    .paymentStatus(row.getPaymentStatus())
                    .flight(FlightInfoDTO.builder()
                            .flightId(row.getFlightId())
                            .flightNo(row.getFlightNo())
                            .departureCity(row.getDepartureCity())
                            .destinationCity(row.getDestinationCity())
                            .departureTime(row.getDepartureTime())
                            .airlineCompany(row.getAirlineCompany())
                            .price(row.getPrice())
                            .build())
                    .user(UserInfoDTO.builder()
                            .userId(row.getUserId())
                            .firstName(row.getUserFirstName())
                            .lastName(row.getUserLastName())
                            .email(row.getUserEmail())
                            .build())
                    .passengers(new ArrayList<>())
                    .seatNumbers(new ArrayList<>())
                    .build());

            ReservationDetailsDTO dto = grouped.get(row.getReservationId());

            if (row.getPassengerFirstName() != null) {
                PassengerInfoDTO p = new PassengerInfoDTO(row.getPassengerFirstName(), row.getPassengerLastName());
                if (!dto.getPassengers().contains(p)) {
                    dto.getPassengers().add(p);
                }
            }

            if (row.getSeatNumber() != null && !dto.getSeatNumbers().contains(row.getSeatNumber())) {
                dto.getSeatNumbers().add(row.getSeatNumber());
            }
        }

        return new ArrayList<>(grouped.values());
    }
}
