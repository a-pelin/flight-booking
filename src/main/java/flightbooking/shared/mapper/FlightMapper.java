package flightbooking.shared.mapper;

import flightbooking.flight.dto.FlightDTO;
import flightbooking.reservation.dto.SeatDTO;
import flightbooking.flight.domain.Flight;
import org.hibernate.Hibernate;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class FlightMapper {
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private SeatMapper seatMapper;

    public FlightDTO convertToDTO(Flight flight) {
        FlightDTO flightDTO = modelMapper.map(flight, FlightDTO.class);

        if (Hibernate.isInitialized(flight.getSeats()) && flight.getSeats() != null) {
            List<SeatDTO> seats = flight.getSeats().stream()
                    .map(seat -> seatMapper.convertToDTO(seat))
                    .toList();

            flightDTO.setSeats(seats);
        }
        return flightDTO;
    }

    public Flight convertToEntity(FlightDTO flightDTO) {
        return modelMapper.map(flightDTO, Flight.class);
    }

    public List<FlightDTO> dtoList(List<Flight> flights) {
        return flights.stream()
                .map(this::convertToDTO)
                .toList();
    }

    public FlightDTO convertToDTO(Flight flight, int numOfSeats) {
        FlightDTO flightDTO = modelMapper.map(flight, FlightDTO.class);
        if (flight.getSeats() != null) {
            List<SeatDTO> seats = flight.getSeats().stream()
                    .map(seat -> seatMapper.convertToDTO(seat))
                    .toList();

            flightDTO.setSeats(seats);
        }

        flightDTO.setEstimatedTotalPrice(flightDTO.getPrice() * numOfSeats);
        return flightDTO;
    }

    public List<FlightDTO> dtoList(List<Flight> flights, int numOfSeats) {
        return flights.stream()
                .map(f -> convertToDTO(f, numOfSeats))
                .toList();
    }
}
