package com.foodorder;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/plain");
        response.setHeader("Access-Control-Allow-Origin", "*");

        PrintWriter out = response.getWriter();

        try {

            String email =
                    request.getParameter("email");

            String password =
                    request.getParameter("password");

            Connection con =
                    DBConnection.getConnection();

            String sql =
                    "SELECT id, name " +
                    "FROM users " +
                    "WHERE email = ? AND password = ?";

            PreparedStatement ps =
                    con.prepareStatement(sql);

            ps.setString(1, email);
            ps.setString(2, password);

            ResultSet rs =
                    ps.executeQuery();

            if (rs.next()) {

                int userId =
                        rs.getInt("id");

                String name =
                        rs.getString("name");

                out.println("LOGIN SUCCESS");
                out.println("USER ID: " + userId);
                out.println("NAME: " + name);

            } else {

                out.println("INVALID LOGIN");

            }

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {

            out.println("LOGIN ERROR:");
            out.println(e.getMessage());
        }
    }
}