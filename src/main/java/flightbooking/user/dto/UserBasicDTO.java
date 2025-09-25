package flightbooking.user.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserBasicDTO {
    private Long userId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
}

