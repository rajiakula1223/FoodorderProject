
package com.foodorder;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@WebServlet("/admin-orders")
public class AdminServlet extends HttpServlet {

    private boolean isAdmin(HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        return session != null &&
               "ADMIN".equals(session.getAttribute("role"));
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/plain;charset=UTF-8");

        if (!isAdmin(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.getWriter().write("Admin access required.");
            return;
        }

        String sql =
            "SELECT o.id, u.name, u.email, o.phone, " +
            "o.address, o.pincode, o.total_amount, " +
            "o.status, o.created_at, f.name AS food_name, " +
            "oi.quantity, oi.price " +
            "FROM orders o " +
            "JOIN users u ON o.user_id = u.id " +
            "JOIN order_items oi ON o.id = oi.order_id " +
            "JOIN foods f ON oi.food_id = f.id " +
            "ORDER BY o.id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                response.getWriter().println(
                    rs.getInt("id") + " | " +
                    rs.getString("name") + " | " +
                    rs.getString("email") + " | " +
                    rs.getString("phone") + " | " +
                    rs.getString("address") + " | " +
                    rs.getString("pincode") + " | " +
                    rs.getBigDecimal("total_amount") + " | " +
                    rs.getString("status") + " | " +
                    rs.getTimestamp("created_at") + " | " +
                    rs.getString("food_name") + " | " +
                    rs.getInt("quantity") + " | " +
                    rs.getBigDecimal("price")
                );
            }

        } catch (Exception e) {

            getServletContext().log("Admin orders error", e);
            response.setStatus(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("Unable to load orders.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/plain;charset=UTF-8");

        if (!isAdmin(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.getWriter().write("Admin access required.");
            return;
        }

        try {

            int orderId = Integer.parseInt(
                request.getParameter("orderId"));

            if (orderId <= 0) {
                throw new NumberFormatException();
            }

            String sql =
                "UPDATE orders SET status = 'CONFIRMED' " +
                "WHERE id = ? AND status = 'PLACED'";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, orderId);

                int updated = ps.executeUpdate();

                if (updated == 1) {
                    response.getWriter().write(
                        "ORDER CONFIRMED");
                } else {
                    response.setStatus(
                        HttpServletResponse.SC_CONFLICT);
                    response.getWriter().write(
                        "Order not found or already processed.");
                }
            }

        } catch (NumberFormatException e) {

            response.setStatus(
                HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("Invalid order ID.");

        } catch (Exception e) {

            getServletContext().log("Order confirmation error", e);
            response.setStatus(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write(
                "Unable to confirm order.");
        }
    }
}
