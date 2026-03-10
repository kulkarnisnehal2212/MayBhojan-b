package com.maybhojan.service;

import com.maybhojan.model.*;
import com.maybhojan.repository.*;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class PayoutService {

    private final OrderRepository orderRepository;
    private final PayoutRepository payoutRepository;
    private final UserRepository userRepository;

    public PayoutService(OrderRepository orderRepository,
                         PayoutRepository payoutRepository,
                         UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.payoutRepository = payoutRepository;
        this.userRepository = userRepository;
    }

    // ================= DELIVERY BALANCE =================

    public Double getAvailableDeliveryBalance(User delivery) {

        Double totalEarned =
                orderRepository.getTotalDeliveryEarnings(delivery.getId());

        if (totalEarned == null) totalEarned = 0.0;

        Double totalPaid =
                payoutRepository.findByUser(delivery)
                        .stream()
                        .filter(p -> p.getStatus() == PayoutStatus.PAID)
                        .mapToDouble(Payout::getAmount)
                        .sum();

        return totalEarned - totalPaid;
    }

    // ================= PROVIDER BALANCE =================

    public Double getAvailableProviderBalance(User provider) {

        Double totalEarned =
                orderRepository.getTotalRevenue(provider.getId());

        if (totalEarned == null) totalEarned = 0.0;

        Double totalPaid =
                payoutRepository.findByUser(provider)
                        .stream()
                        .filter(p -> p.getStatus() == PayoutStatus.PAID)
                        .mapToDouble(Payout::getAmount)
                        .sum();

        return totalEarned - totalPaid;
    }
}