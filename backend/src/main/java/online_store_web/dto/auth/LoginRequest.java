package online_store_web.dto.auth;

public class LoginRequest {
    private String email;

    public LoginRequest() {

    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
