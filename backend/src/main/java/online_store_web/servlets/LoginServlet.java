package online_store_web.servlets;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        BufferedReader reader;
        try {
            reader = request.getReader();
        } catch (IOException e) {
            response.setStatus(400);
            response.setContentType("text/plain; charset=UTF-8");

            PrintWriter Output = response.getWriter();
            Output.write("No JSON body provided");
            return;
        }
    }
}
