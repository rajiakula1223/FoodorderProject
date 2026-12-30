
package com.foodorder;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.mindrot.jbcrypt.BCrypt;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/plain;charset=UTF-8");

        PrintWriter out = response.getWriter();

        String email = request.getParameter("email");
        String password = request.getParameter("password");

        if (email == null || password == null ||
            email.isBlank() || password.isBlank()) {

            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.println("Please enter email and password.");
            return;
        }

        String sql =
            "SELECT id, name, password, role FROM users WHERE email = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email.trim());

            try (ResultSet rs = ps.executeQuery()) {

                boolean loginSuccess = false;

                while (rs.next()) {

                    String storedHash = rs.getString("password");

                    if (storedHash != null &&
                        BCrypt.checkpw(password, storedHash)) {

                        int userId = rs.getInt("id");
                        String userName = rs.getString("name");
                        String role = rs.getString("role");

                        if (role == null) {
                            role = "CUSTOMER";
                        }

                        HttpSession session = request.getSession(true);
                        request.changeSessionId();

                        session.setAttribute("userId", userId);
                        session.setAttribute("userName", userName);
                        session.setAttribute("role", role);

                        out.println("LOGIN SUCCESS");
                        out.println("USER ID: " + userId);
                        out.println("NAME: " + userName);
                        out.println("ROLE: " + role);

                        loginSuccess = true;
                        break;
                    }
                }

                if (!loginSuccess) {
                    response.setStatus(
                        HttpServletResponse.SC_UNAUTHORIZED);
                    out.println("INVALID LOGIN");
                }
            }

        } catch (Exception e) {

            getServletContext().log("Login failed", e);

            response.setStatus(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR);

            out.println("LOGIN ERROR");
        }
    }
}
