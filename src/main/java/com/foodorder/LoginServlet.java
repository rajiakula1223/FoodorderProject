
package com.foodorder;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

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

        response.setContentType("text/plain");
        response.setCharacterEncoding("UTF-8");

        PrintWriter out = response.getWriter();

        String email = request.getParameter("email");
        String password = request.getParameter("password");

        if (email == null || password == null ||
            email.isBlank() || password.isBlank()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.println("Please enter email and password.");
            return;
        }

        String sql = "SELECT id, name, password FROM users WHERE email = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String storedHash = rs.getString("password");

                    if (storedHash != null &&
                        BCrypt.checkpw(password, storedHash)) {

                        out.println("LOGIN SUCCESS");
                        out.println("USER ID: " + rs.getInt("id"));
                        out.println("NAME: " + rs.getString("name"));

                    } else {
                        response.setStatus(
                                HttpServletResponse.SC_UNAUTHORIZED);
                        out.println("INVALID LOGIN");
                    }

                } else {
                    response.setStatus(
                            HttpServletResponse.SC_UNAUTHORIZED);
                    out.println("INVALID LOGIN");
                }
            }

        } catch (Exception e) {
            response.setStatus(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.println("LOGIN ERROR: " + e.getMessage());
        }
    }
}
