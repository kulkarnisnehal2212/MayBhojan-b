package com.maybhojan.controller;

import com.maybhojan.dto.PayoutRequest;
import com.maybhojan.model.*;
import com.maybhojan.repository.*;
import com.maybhojan.service.PayoutService;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api")
public class PayoutController {

    private final PayoutRepository payoutRepository;
    private final UserRepository userRepository;
    private final PayoutService payoutService;

    public PayoutController(PayoutRepository payoutRepository,
                            UserRepository userRepository,
                            PayoutService payoutService) {
        this.payoutRepository = payoutRepository;
        this.userRepository = userRepository;
        this.payoutService = payoutService;
    }

    // ================= DELIVERY REQUEST PAYOUT =================

    @PostMapping("/delivery/request-payout")
    public String requestDeliveryPayout(@RequestBody PayoutRequest request,
                                        Authentication authentication) {

        User delivery = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Delivery not found"));

        Double availableBalance =
                payoutService.getAvailableDeliveryBalance(delivery);

        if (request.getAmount() == null || request.getAmount() <= 0) {
            return "Invalid payout amount";
        }

        if (request.getAmount() > availableBalance) {
            return "Requested amount exceeds available balance";
        }

        Payout payout = new Payout();
        payout.setUser(delivery);
        payout.setAmount(request.getAmount());
        payout.setStatus(PayoutStatus.REQUESTED);
        payout.setRequestedAt(LocalDateTime.now());

        payoutRepository.save(payout);

        return "Delivery payout request submitted";
    }
    // ================= PROVIDER REQUEST PAYOUT =================

    @PostMapping("/provider/request-payout")
    public String requestProviderPayout(@RequestBody PayoutRequest request,
                                        Authentication authentication) {

        User provider = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Provider not found"));

        Double availableBalance =
                payoutService.getAvailableProviderBalance(provider);

        if (request.getAmount() == null || request.getAmount() <= 0) {
            return "Invalid payout amount";
        }

        if (request.getAmount() > availableBalance) {
            return "Requested amount exceeds available balance";
        }

        Payout payout = new Payout();
        payout.setUser(provider);
        payout.setAmount(request.getAmount());
        payout.setStatus(PayoutStatus.REQUESTED);
        payout.setRequestedAt(LocalDateTime.now());

        payoutRepository.save(payout);

        return "Provider payout request submitted";
    }

    // ================= VIEW DELIVERY PAYOUT HISTORY =================

    @GetMapping("/delivery/payouts")
    public List<Payout> getDeliveryPayouts(Authentication authentication) {

        User delivery = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Delivery not found"));

        return payoutRepository.findByUser(delivery);
    }

    // ================= VIEW PROVIDER PAYOUT HISTORY =================

    @GetMapping("/provider/payouts")
    public List<Payout> getProviderPayouts(Authentication authentication) {

        User provider = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Provider not found"));

        return payoutRepository.findByUser(provider);
    }

    // ================= ADMIN APPROVE PAYOUT =================

    @PutMapping("/admin/payout/{id}/approve")
    public String approvePayout(@PathVariable Long id) {

        Payout payout = payoutRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payout not found"));

        payout.setStatus(PayoutStatus.PAID);
        payout.setProcessedAt(LocalDateTime.now());

        payoutRepository.save(payout);

        return "Payout approved and marked as PAID";
    }

    // ================= ADMIN REJECT PAYOUT =================

    @PutMapping("/admin/payout/{id}/reject")
    public String rejectPayout(@PathVariable Long id) {

        Payout payout = payoutRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payout not found"));

        payout.setStatus(PayoutStatus.REJECTED);
        payout.setProcessedAt(LocalDateTime.now());

        payoutRepository.save(payout);

        return "Payout rejected";
    }
}