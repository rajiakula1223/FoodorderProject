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

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/plain");
        response.setHeader("Access-Control-Allow-Origin", "*");

        PrintWriter out = response.getWriter();

        try {

            // GET DATA FROM FRONTEND

            String name =
                    request.getParameter("name");

            String email =
                    request.getParameter("email");

            String password =
                    request.getParameter("password");

            String phone =
                    request.getParameter("phone");

            String pincode =
                    request.getParameter("pincode");

            String address =
                    request.getParameter("address");


            // CONNECT TO DATABASE

            Connection con =
                    DBConnection.getConnection();


            // INSERT DATA

            String sql =
                    "INSERT INTO users " +
                    "(name, email, password, phone, pincode, address) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";


            PreparedStatement ps =
                    con.prepareStatement(sql);


            ps.setString(1, name);

            ps.setString(2, email);

            ps.setString(3, password);

            ps.setString(4, phone);

            ps.setString(5, pincode);

            ps.setString(6, address);


            // EXECUTE

            ps.executeUpdate();


            // CLOSE

            ps.close();

            con.close();


            // SUCCESS

            out.println(
                    "Registration successful!"
            );


        } catch (Exception e) {

            out.println(
                    "REGISTRATION ERROR:"
            );

            out.println(
                    e.getMessage()
            );

        }

    }

}