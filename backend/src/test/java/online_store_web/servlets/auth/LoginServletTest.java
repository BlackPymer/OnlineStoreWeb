package online_store_web.servlets.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import online_store_web.dto.auth.LoginRequest;
import online_store_web.dto.auth.LoginResponse;
import online_store_web.services.auth.AuthService;
import online_store_web.testsupport.HttpMocks;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.security.auth.login.LoginException;
import java.io.BufferedReader;
import java.io.StringReader;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class LoginServletTest {
    private AuthService authService;
    private LoginServlet servlet;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private StringWriter body;

    @BeforeEach
    void setUp() throws Exception {
        authService = mock(AuthService.class);
        servlet = new LoginServlet(authService);
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        body = HttpMocks.attachWriter(response);
    }

    @Test
    void validLoginReturnsJsonToken() throws Exception {
        when(request.getReader()).thenReturn(new BufferedReader(new StringReader("{\"email\":\"bob@example.com\"}")));
        when(authService.login(new LoginRequest("bob@example.com"))).thenReturn(new LoginResponse("token-123"));

        servlet.doPost(request, response);

        verify(request).setCharacterEncoding("UTF-8");
        verify(response).setStatus(200);
        verify(response).setContentType("application/json");
        verify(response).setCharacterEncoding("UTF-8");
        LoginResponse parsed = new ObjectMapper().readValue(body.toString(), LoginResponse.class);
        assertEquals("token-123", parsed.token());
    }

    @Test
    void invalidJsonReturns400() throws Exception {
        when(request.getReader()).thenReturn(new BufferedReader(new StringReader("not-json")));

        servlet.doPost(request, response);

        verify(response).setStatus(400);
        verify(response).setContentType("text/plain; charset=UTF-8");
        assertEquals("No JSON body provided", body.toString());
        verifyNoInteractions(authService);
    }

    @Test
    void loginErrorReturns401() throws Exception {
        when(request.getReader()).thenReturn(new BufferedReader(new StringReader("{\"email\":\"bob@example.com\"}")));
        when(authService.login(any())).thenThrow(new LoginException("Login failed"));

        servlet.doPost(request, response);

        verify(response).setStatus(401);
        verify(response).setContentType("text/plain; charset=UTF-8");
        assertEquals("Login failed", body.toString());
    }
}
