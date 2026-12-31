package online_store_web.testsupport;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class HttpMocks {
    private HttpMocks() {
    }

    public static HttpSession mockSession() {
        HttpSession session = mock(HttpSession.class);
        Map<String, Object> attributes = new HashMap<>();
        when(session.getAttribute(anyString())).thenAnswer(invocation -> attributes.get(invocation.getArgument(0)));
        doAnswer(invocation -> {
            attributes.put(invocation.getArgument(0), invocation.getArgument(1));
            return null;
        }).when(session).setAttribute(anyString(), any());
        doAnswer(invocation -> {
            attributes.remove(invocation.getArgument(0));
            return null;
        }).when(session).removeAttribute(anyString());
        return session;
    }

    public static StringWriter attachWriter(HttpServletResponse response) throws Exception {
        StringWriter stringWriter = new StringWriter();
        when(response.getWriter()).thenReturn(new PrintWriter(stringWriter, true));
        return stringWriter;
    }

    public static HttpSession attachSession(HttpServletRequest request, HttpSession session) {
        when(request.getSession()).thenReturn(session);
        when(request.getSession(true)).thenReturn(session);
        return session;
    }
}
