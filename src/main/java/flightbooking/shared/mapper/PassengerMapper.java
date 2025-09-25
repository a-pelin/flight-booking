package flightbooking.shared.mapper;

import flightbooking.reservation.dto.PassengerDTO;
import flightbooking.reservation.domain.Passenger;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class PassengerMapper {
    @Autowired
    private ModelMapper mapper;

    public PassengerDTO toDTO(Passenger passenger) {
        return mapper.map(passenger, PassengerDTO.class);
    }

    public List<PassengerDTO> dtoPassengers(List<Passenger> passengers) {
        return passengers.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public Passenger toEntity(PassengerDTO dto) {
        return mapper.map(dto, Passenger.class);
    }

    public List<Passenger> passengersList(List<PassengerDTO> dtoList) {
        return dtoList.stream()
                .map(this::toEntity)
                .collect(Collectors.toList());
    }
}
