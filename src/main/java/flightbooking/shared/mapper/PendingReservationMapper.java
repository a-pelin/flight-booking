package flightbooking.shared.mapper;

import flightbooking.reservation.domain.PendingReservation;
import flightbooking.reservation.dto.PendingReservationDTO;
import flightbooking.reservation.dto.SeatDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class PendingReservationMapper {
    @Autowired
    private SeatMapper seatMapper;

    public PendingReservationDTO convertToDTO(PendingReservation p) {
        if (p == null) return null;

        List<SeatDTO> seats = p.getSeats().stream()
                .map(seat -> seatMapper.convertToDTO(seat))
                .toList();

        return PendingReservationDTO.builder()
                .pendingReservationId(p.getPendingReservationId())
                .flightId(p.getFlight().getFlightId())
                .numOfSeats(p.getNumOfSeats())
                .seats(seats)
                .build();
    }

    public List<PendingReservationDTO> dtoList(List<PendingReservation> pendingReservations) {
        return pendingReservations.stream().map(this::convertToDTO).collect(Collectors.toList());
    }
}
