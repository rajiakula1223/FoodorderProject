
package com.foodorder;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/place-order")
public class OrderServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/plain;charset=UTF-8");

        int userId = 0;
        int itemCount = 0;

        try {
            userId = Integer.parseInt(request.getParameter("userId"));
            itemCount = Integer.parseInt(request.getParameter("itemCount"));

            String address = request.getParameter("address");
            String phone = request.getParameter("phone");
            String pincode = request.getParameter("pincode");

            if (userId <= 0 || itemCount <= 0 || itemCount > 100 ||
                address == null || address.trim().isEmpty() ||
                phone == null || !phone.matches("\\d{10}") ||
                pincode == null || !pincode.matches("\\d{6}")) {

                response.getWriter().write("Invalid order details!");
                return;
            }

            try (Connection con = DBConnection.getConnection()) {

                con.setAutoCommit(false);

                try {
                    BigDecimal totalAmount = BigDecimal.ZERO;

                    String orderSql =
                        "INSERT INTO orders " +
                        "(user_id, total_amount, status, address, phone, pincode) " +
                        "VALUES (?, ?, ?, ?, ?, ?)";

                    try (PreparedStatement orderStmt =
                             con.prepareStatement(
                                 orderSql,
                                 Statement.RETURN_GENERATED_KEYS)) {

                        orderStmt.setInt(1, userId);
                        orderStmt.setBigDecimal(2, totalAmount);
                        orderStmt.setString(3, "PLACED");
                        orderStmt.setString(4, address.trim());
                        orderStmt.setString(5, phone);
                        orderStmt.setString(6, pincode);

                        orderStmt.executeUpdate();

                        int orderId;

                        try (ResultSet keys =
                                 orderStmt.getGeneratedKeys()) {

                            if (!keys.next()) {
                                throw new Exception("Order ID not generated");
                            }

                            orderId = keys.getInt(1);
                        }

                        String foodSql =
                            "SELECT price FROM foods WHERE id = ?";

                        String itemSql =
                            "INSERT INTO order_items " +
                            "(order_id, food_id, quantity, price) " +
                            "VALUES (?, ?, ?, ?)";

                        try (PreparedStatement foodStmt =
                                 con.prepareStatement(foodSql);
                             PreparedStatement itemStmt =
                                 con.prepareStatement(itemSql)) {

                            for (int i = 0; i < itemCount; i++) {

                                int foodId = Integer.parseInt(
                                    request.getParameter("foodId" + i));

                                int quantity = Integer.parseInt(
                                    request.getParameter("quantity" + i));

                                if (foodId <= 0 || quantity <= 0) {
                                    throw new Exception("Invalid food item");
                                }

                                foodStmt.setInt(1, foodId);

                                BigDecimal price;

                                try (ResultSet rs =
                                         foodStmt.executeQuery()) {

                                    if (!rs.next()) {
                                        throw new Exception("Food not found");
                                    }

                                    price = rs.getBigDecimal("price");
                                }

                                BigDecimal itemTotal =
                                    price.multiply(BigDecimal.valueOf(quantity));

                                totalAmount = totalAmount.add(itemTotal);

                                itemStmt.setInt(1, orderId);
                                itemStmt.setInt(2, foodId);
                                itemStmt.setInt(3, quantity);
                                itemStmt.setBigDecimal(4, price);

                                itemStmt.executeUpdate();
                            }
                        }

                        try (PreparedStatement updateStmt =
                                 con.prepareStatement(
                                     "UPDATE orders SET total_amount = ? WHERE id = ?")) {

                            updateStmt.setBigDecimal(1, totalAmount);
                            updateStmt.setInt(2, orderId);
                            updateStmt.executeUpdate();
                        }
                    }

                    con.commit();

                    response.getWriter().write(
                        "Order placed successfully!");

                } catch (Exception e) {

                    con.rollback();

                    throw e;

                } finally {
                    con.setAutoCommit(true);
                }
            }

        } catch (Exception e) {

            getServletContext().log("Order placement failed", e);

            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("Order could not be placed.");
        }
    }
}
