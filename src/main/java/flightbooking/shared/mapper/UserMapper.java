package flightbooking.shared.mapper;

import flightbooking.reservation.dto.ReservationDTO;
import flightbooking.shared.mapper.ReservationMapper;
import flightbooking.user.dto.UserDTO;
import flightbooking.user.domain.User;
import org.hibernate.Hibernate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
public class UserMapper {
    @Autowired
    private ReservationMapper reservationMapper;

    public UserDTO convertToDTO(User user) {
        if (user == null) return null;

        List<ReservationDTO> reservationDTOS = Collections.emptyList();
        if (Hibernate.isInitialized(user.getReservations()) && (user.getReservations() != null)) {
            reservationDTOS = reservationMapper.dtoList(user.getReservations());
        }

        return UserDTO.builder()
                .userId(user.getUserId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .reservations(new ArrayList<>(reservationDTOS))
                .build();
    }

    public User convertToEntity(UserDTO dto) {
        if (dto == null) return null;

        return User.builder()
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .phone(dto.getPhone())
                .email(dto.getEmail())
                .build();
    }

    public List<UserDTO> dtoList(List<User> users) {
        return users.stream()
                .map(this::convertToDTO)
                .toList();
    }
}
