package online_store_web.servlets;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class WebUtils {
    private WebUtils() {
    }

    public static void redirect303(HttpServletRequest request, HttpServletResponse response, String path)
            throws IOException {
        response.setStatus(HttpServletResponse.SC_SEE_OTHER);
        response.setHeader("Location", request.getContextPath() + path);
    }

    public static void setFlash(HttpServletRequest request, String message) {
        request.getSession().setAttribute("flash", message);
    }

    public static void setErrors(HttpServletRequest request, List<String> errors) {
        request.getSession().setAttribute("errors", errors);
    }

    public static void setForm(HttpServletRequest request, Map<String, String> form) {
        request.getSession().setAttribute("form", form);
    }

    public static String popFlash(HttpSession session) {
        Object saved = session.getAttribute("flash");
        session.removeAttribute("flash");
        return saved == null ? null : saved.toString();
    }

    public static List<String> popErrors(HttpSession session) {
        Object saved = session.getAttribute("errors");
        session.removeAttribute("errors");

        List<String> errors = new ArrayList<>();
        if (saved instanceof Collection<?> collection) {
            for (Object error : collection) {
                if (error != null) {
                    errors.add(error.toString());
                }
            }
        } else if (saved != null) {
            errors.add(saved.toString());
        }
        return errors;
    }

    public static Map<String, String> popForm(HttpSession session, String... keys) {
        Map<String, String> form = new LinkedHashMap<>();
        for (String key : keys) {
            form.put(key, "");
        }

        Object saved = session.getAttribute("form");
        session.removeAttribute("form");
        if (saved instanceof Map<?, ?> savedForm) {
            for (String key : keys) {
                Object value = savedForm.get(key);
                if (value != null) {
                    form.put(key, value.toString());
                }
            }
        }
        return form;
    }
}
