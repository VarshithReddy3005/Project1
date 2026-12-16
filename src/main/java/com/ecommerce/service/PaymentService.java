
package com.ecommerce.service;

import com.ecommerce.dao.PaymentDAO;
import com.ecommerce.model.Payment;

import java.math.BigDecimal;

public class PaymentService {

    private final PaymentDAO paymentDAO = new PaymentDAO();

    public boolean processCOD(int orderId, BigDecimal amount) {

        if (orderId <= 0 || amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }

        Payment payment = new Payment();
        payment.setOrderId(orderId);
        payment.setPaymentMethod("COD");
        payment.setPaymentStatus("PENDING");
        payment.setAmount(amount);
        payment.setTransactionReference("COD-" + orderId);

        return paymentDAO.addPayment(payment);
    }

    public boolean processTestPayment(int orderId, BigDecimal amount) {

        if (orderId <= 0 || amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }

        Payment payment = new Payment();
        payment.setOrderId(orderId);
        payment.setPaymentMethod("TEST");
        payment.setPaymentStatus("SUCCESS");
        payment.setAmount(amount);
        payment.setTransactionReference("TEST-" + orderId);

        return paymentDAO.addPayment(payment);
    }

    public Payment getPayment(int orderId) {
        return paymentDAO.getPaymentByOrderId(orderId);
    }

    public boolean updateStatus(int orderId, String status) {

        if (orderId <= 0 || status == null) {
            return false;
        }

        if (!status.equals("PENDING") &&
            !status.equals("SUCCESS") &&
            !status.equals("FAILED")) {
            return false;
        }

        return paymentDAO.updatePaymentStatus(orderId, status);
    }
}
