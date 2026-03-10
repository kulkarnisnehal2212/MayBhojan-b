package com.maybhojan.controller;

import com.maybhojan.model.Order;
import com.maybhojan.model.OrderStatus;
import com.maybhojan.repository.OrderRepository;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {

    private final OrderRepository orderRepository;

    public PaymentController(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    // ✅ Confirm Online Payment (Simulated)
    @PutMapping("/confirm/{orderId}")
    public String confirmPayment(@PathVariable Long orderId,
                                 @RequestParam String reference) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (!order.getStatus().equals(OrderStatus.PAYMENT_PENDING)) {
            return "Invalid payment state";
        }

        // ⏳ Expiry check
        if (LocalDateTime.now().isAfter(order.getPaymentExpiryTime())) {
            order.setStatus(OrderStatus.CANCELLED);
            orderRepository.save(order);
            return "Payment session expired";
        }

        if (reference.length() < 6) {
            return "Invalid payment reference";
        }

        order.setPaymentCompleted(true);
        order.setPaymentReference(reference);
        order.setStatus(OrderStatus.PLACED);

        orderRepository.save(order);

        return "Payment confirmed successfully";
    }

    // ❌ Cancel Payment
    @PutMapping("/cancel/{orderId}")
    public String cancelPayment(@PathVariable Long orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        order.setStatus(OrderStatus.PAYMENT_FAILED);
        orderRepository.save(order);

        return "Payment cancelled";
    }
}