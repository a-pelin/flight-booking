package flightbooking.user.dto;

public class AuthenticationResponse {
    private String token;
    private String email;
    private String role;
    private Long userId;
    private String firstName;
    private String phone;

    public AuthenticationResponse(String token, String email, String role, Long userId, String firstName, String phone) {
        this.token = token;
        this.email = email;
        this.role = role;
        this.userId = userId;
        this.firstName = firstName;
        this.phone = phone;
    }

    public String getToken() {
        return token;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
