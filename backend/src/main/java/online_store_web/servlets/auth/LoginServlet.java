package online_store_web.servlets.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import online_store_web.dto.auth.LoginRequest;
import online_store_web.dto.auth.LoginResponse;
import online_store_web.services.auth.AuthService;

import javax.security.auth.login.LoginException;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final AuthService authService;

    public LoginServlet() {
        this(new AuthService());
    }

    public LoginServlet(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        try {
            LoginRequest loginRequest = objectMapper.readValue(request.getReader(), LoginRequest.class);
            LoginResponse resp = authService.login(loginRequest);
            response.setStatus(200);
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            objectMapper.writeValue(response.getWriter(), resp);
        } catch (IOException e) {
            response.setStatus(400);
            response.setContentType("text/plain; charset=UTF-8");

            PrintWriter Output = response.getWriter();
            Output.write("No JSON body provided");
        } catch (LoginException e) {
            response.setStatus(401);
            response.setContentType("text/plain; charset=UTF-8");
            PrintWriter Output = response.getWriter();
            Output.write(e.getMessage());
        }
    }
}
