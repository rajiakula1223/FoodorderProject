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

@WebServlet("/order-history")
public class OrderHistoryServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/plain");
        response.setHeader("Access-Control-Allow-Origin", "*");

        PrintWriter out = response.getWriter();

        try {

            // ===============================
            // GET USER ID
            // ===============================

            int userId =
                    Integer.parseInt(
                            request.getParameter("userId")
                    );


            // ===============================
            // DATABASE CONNECTION
            // ===============================

            Connection con =
                    DBConnection.getConnection();


            // ===============================
            // SQL QUERY
            // ===============================

            String sql =
                    "SELECT o.id AS order_id, " +
                    "o.total_amount, " +
                    "o.status, " +
                    "o.address, " +
                    "o.created_at, " +
                    "f.name AS food_name, " +
                    "oi.quantity, " +
                    "oi.price " +
                    "FROM orders o " +
                    "JOIN order_items oi " +
                    "ON o.id = oi.order_id " +
                    "JOIN foods f " +
                    "ON oi.food_id = f.id " +
                    "WHERE o.user_id = ? " +
                    "ORDER BY o.id DESC";


            PreparedStatement ps =
                    con.prepareStatement(sql);

            ps.setInt(1, userId);


            // ===============================
            // EXECUTE QUERY
            // ===============================

            ResultSet rs =
                    ps.executeQuery();


            // ===============================
            // SEND DATA
            // ===============================

            while (rs.next()) {

                out.println(
                    rs.getInt("order_id")
                    + " | "
                    + rs.getString("food_name")
                    + " | "
                    + rs.getInt("quantity")
                    + " | "
                    + rs.getDouble("price")
                    + " | "
                    + rs.getDouble("total_amount")
                    + " | "
                    + rs.getString("status")
                    + " | "
                    + rs.getString("address")
                    + " | "
                    + rs.getTimestamp("created_at")
                );
            }


            // ===============================
            // CLOSE
            // ===============================

            rs.close();
            ps.close();
            con.close();


        } catch (Exception e) {

            out.println("ORDER HISTORY ERROR:");
            out.println(e.getMessage());
        }
    }
}