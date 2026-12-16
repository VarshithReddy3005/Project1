
package com.ecommerce.dao;

import com.ecommerce.model.Payment;
import com.ecommerce.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PaymentDAO {

    public boolean addPayment(Payment payment) {

        String sql = "INSERT INTO payments " +
                "(order_id, payment_method, payment_status, amount, transaction_reference) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, payment.getOrderId());
            ps.setString(2, payment.getPaymentMethod());
            ps.setString(3, payment.getPaymentStatus());
            ps.setBigDecimal(4, payment.getAmount());
            ps.setString(5, payment.getTransactionReference());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Payment insert failed: " + e.getMessage());
            return false;
        }
    }

    public Payment getPaymentByOrderId(int orderId) {

        String sql = "SELECT * FROM payments WHERE order_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, orderId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Payment payment = new Payment();
                    payment.setPaymentId(rs.getInt("payment_id"));
                    payment.setOrderId(rs.getInt("order_id"));
                    payment.setPaymentMethod(rs.getString("payment_method"));
                    payment.setPaymentStatus(rs.getString("payment_status"));
                    payment.setAmount(rs.getBigDecimal("amount"));
                    payment.setTransactionReference(
                            rs.getString("transaction_reference"));
                    return payment;
                }
            }

        } catch (SQLException e) {
            System.err.println("Payment fetch failed: " + e.getMessage());
        }

        return null;
    }

    public boolean updatePaymentStatus(int orderId, String status) {

        String sql = "UPDATE payments SET payment_status = ? WHERE order_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, orderId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Payment update failed: " + e.getMessage());
            return false;
        }
    }
}
