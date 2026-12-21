package online_store_web.servlets.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import online_store_web.dto.auth.LoginRequest;
import online_store_web.services.auth.AuthService;

import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final AuthService authService = new AuthService();
    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        try {
            LoginRequest loginRequest = objectMapper.readValue(request.getReader(),LoginRequest.class);

        } catch (IOException e) {
            response.setStatus(400);
            response.setContentType("text/plain; charset=UTF-8");

            PrintWriter Output = response.getWriter();
            Output.write("No JSON body provided");
            return;
        }
    }
}
