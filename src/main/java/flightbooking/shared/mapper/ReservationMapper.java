package flightbooking.shared.mapper;

import flightbooking.reservation.dto.PassengerDTO;
import flightbooking.reservation.dto.ReservationDTO;
import flightbooking.reservation.domain.Reservation;
import flightbooking.reservation.domain.Seat;
import org.hibernate.Hibernate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class ReservationMapper {
    @Autowired
    private PassengerMapper passengerMapper;

    public ReservationDTO convertToDTO(Reservation r) {
        if (r == null) return null;

        List<String> seatNumbers = Collections.emptyList();
        if (Hibernate.isInitialized(r.getSeats()) && r.getSeats() != null) {
            seatNumbers = r.getSeats().stream()
                    .map(Seat::getSeatNumber)
                    .toList();
        }

        List<PassengerDTO> passengerDTOs = Collections.emptyList();
        if (Hibernate.isInitialized(r.getPassengers()) && r.getPassengers() != null) {
            passengerDTOs = passengerMapper.dtoPassengers(r.getPassengers());
        }

        return ReservationDTO.builder()
                .reservationId(r.getReservationId())
                .flightId(r.getFlight().getFlightId())
                .userId(r.getUser() != null ? r.getUser().getUserId() : null)
                .email(r.getEmail())
                .phone(r.getPhone())
                .numOfSeats(r.getNumOfSeats())
                .seats(new ArrayList<>(seatNumbers))
                .reservationTime(r.getReservationTime())
                .paymentStatus(r.getPaymentStatus())
                .reservationStatus(r.getReservationStatus())
                .passengers(new ArrayList<>(passengerDTOs)) //passengerMapper.dtoPassengers(r.getPassengers())
                .build();
    }

    public List<ReservationDTO> dtoList(List<Reservation> reservations) {
        return reservations.stream()
                .map(this::convertToDTO)
                .toList();
    }

    public Reservation convertToEntity(ReservationDTO dto) {
        if (dto == null) return null;

        Reservation reservation = new Reservation();

        reservation.setEmail(dto.getEmail());
        reservation.setPhone(dto.getPhone());
        reservation.setNumOfSeats(dto.getNumOfSeats());
        reservation.setSeats(new ArrayList<>());
        reservation.setPassengers(passengerMapper.passengersList(dto.getPassengers()));
        reservation.setPendingReservationId(dto.getPendingReservationId());

        return reservation;
    }
}
