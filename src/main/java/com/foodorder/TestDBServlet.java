package com.foodorder;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;

@WebServlet("/test-db")
public class TestDBServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/plain");

        PrintWriter out = response.getWriter();

        try {

            Connection con = DBConnection.getConnection();

            if (con != null) {

                out.println("Database Connected Successfully!");

                con.close();

            } else {

                out.println("Database Connection Failed!");

            }

        } catch (Exception e) {

            out.println("DATABASE ERROR:");
            out.println(e.getMessage());

        }
    }
}