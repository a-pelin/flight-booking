package flightbooking.user.app;

import flightbooking.user.domain.User;
import flightbooking.reservation.dto.ReservationDTO;
import flightbooking.user.dto.UserBasicDTO;
import flightbooking.user.dto.UserDTO;
import flightbooking.shared.mapper.UserMapper;
import flightbooking.shared.exception.UserNotFoundException;
import flightbooking.user.domain.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private UserMapper userMapper;

    public UserDTO getUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User with ID " + userId + " not found."));

        return userMapper.convertToDTO(user);
    }

    public List<UserDTO> getAllUsers() {
        List<User> users = userRepository.findAll();
        return userMapper.dtoList(users);
    }

    public List<UserBasicDTO> getAllUsersByName(String firstName, String lastName) {
        List<User> users = userRepository.findByFirstNameAndLastName(firstName, lastName);

        return users.stream()
                .map(user -> UserBasicDTO.builder()
                        .userId(user.getUserId())
                        .firstName(user.getFirstName())
                        .lastName(user.getLastName())
                        .email(user.getEmail())
                        .phone(user.getPhone())
                        .build())
                .collect(Collectors.toList());
    }

    public UserDTO getUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User with email " + email + " not found."));
        UserDTO userDTO = userMapper.convertToDTO(user);

        userDTO.getReservations().stream()
                .map(ReservationDTO::getSeats)
                .toList();

        return userDTO;
    }

    public void deleteUserById(Long userId) {
        userRepository.deleteById(userId);
    }

    public List<String> getFirstNameSuggestions(String query) {
        return userRepository.findFirstNamesStartingWith(query);
    }

    public List<String> getLastNameSuggestions(String query) {
        return userRepository.findLastNamesStartingWith(query);
    }
}
