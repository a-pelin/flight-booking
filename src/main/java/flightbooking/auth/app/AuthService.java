package flightbooking.auth.app;

import flightbooking.auth.domain.RoleEnum;
import flightbooking.user.domain.User;
import flightbooking.user.dto.LoginRequest;
import flightbooking.user.dto.AuthenticationResponse;
import flightbooking.user.dto.RegisterRequest;
import flightbooking.user.domain.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JwtService jwtService;

    public AuthenticationResponse login(LoginRequest req) {
        User user = userRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new BadCredentialsException("Invalid credentials.");
        }

        String token = jwtService.generateToken(user);

        return new AuthenticationResponse(token, user.getEmail(), user.getRole().name(), user.getUserId(), user.getFirstName(), user.getPhone());
    }

    public AuthenticationResponse register(RegisterRequest req) {
        User user = new User();
        user.setFirstName(req.getFirstName());
        user.setLastName(req.getLastName());
        user.setEmail(req.getEmail());
        user.setPhone(req.getPhone());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setRole(RoleEnum.USER);
        userRepository.save(user);

        String token = jwtService.generateToken(user);
        return new AuthenticationResponse(token, user.getEmail(), user.getRole().name(), user.getUserId(), user.getFirstName(), user.getPhone());
    }
}
