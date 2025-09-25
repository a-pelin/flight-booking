package flightbooking.shared.mapper;

import flightbooking.reservation.dto.SeatDTO;
import flightbooking.reservation.domain.Seat;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class SeatMapper {
    @Autowired
    private ModelMapper mapper;

    public Seat convertToEntity(SeatDTO seatDTO) {
        return mapper.map(seatDTO, Seat.class);
    }

    public SeatDTO convertToDTO(Seat seat) {
        return mapper.map(seat, SeatDTO.class);
    }
}
