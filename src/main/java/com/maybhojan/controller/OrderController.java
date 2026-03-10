package com.maybhojan.controller;

import com.maybhojan.dto.DeliveryEarningsResponse;
import com.maybhojan.dto.OrderResponse;
import com.maybhojan.dto.PlaceOrderRequest;
import com.maybhojan.dto.ProviderRevenueResponse;
import com.maybhojan.dto.StudentOrderResponse;
import com.maybhojan.model.*;
import com.maybhojan.repository.*;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class OrderController {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final FoodRepository foodRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public OrderController(OrderRepository orderRepository,
                           UserRepository userRepository,
                           FoodRepository foodRepository,
                           SimpMessagingTemplate messagingTemplate) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.foodRepository = foodRepository;
        this.messagingTemplate = messagingTemplate;
    }

    // ================= STUDENT =================

    @PostMapping("/student/order")
    public String placeOrder(@RequestBody PlaceOrderRequest request,
                             Authentication authentication) {

        User student = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Student not found"));

        Food food = foodRepository.findById(request.getFoodId())
                .orElseThrow(() -> new RuntimeException("Food not found"));

        if (!food.getIsAvailable()) {
            return "Food is currently unavailable";
        }

        Order order = new Order();
        order.setStudent(student);
        order.setProvider(food.getProvider());
        order.setFood(food);
        order.setQuantity(request.getQuantity());
        order.setTotalPrice(food.getPrice() * request.getQuantity());
        order.setPaymentMethod(request.getPaymentMethod());

        if ("ONLINE".equalsIgnoreCase(request.getPaymentMethod())) {
            order.setStatus(OrderStatus.PAYMENT_PENDING);
            order.setPaymentCompleted(false);
            order.setPaymentExpiryTime(LocalDateTime.now().plusMinutes(10));
        } else {
            order.setStatus(OrderStatus.PLACED);
            order.setPaymentCompleted(true);
        }

        orderRepository.save(order);

        return "Order created successfully";
    }

    @PutMapping("/student/order/{id}/cancel")
    public String cancelOrder(@PathVariable Long id,
                              Authentication authentication) {

        User student = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Student not found"));

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (!order.getStudent().getId().equals(student.getId())) {
            return "Not authorized";
        }

        if (order.getStatus() == OrderStatus.PREPARING ||
            order.getStatus() == OrderStatus.READY ||
            order.getStatus() == OrderStatus.PICKED_UP ||
            order.getStatus() == OrderStatus.DELIVERED) {

            return "Order cannot be cancelled now";
        }

        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);

        notifyStudent(order);

        return "Order cancelled successfully";
    }

    @GetMapping("/student/orders")
    public List<StudentOrderResponse> getStudentOrders(Authentication authentication) {

        User student = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Student not found"));

        return orderRepository.findByStudent(student)
                .stream()
                .map(order -> new StudentOrderResponse(
                        order.getId(),
                        order.getFood().getName(),
                        order.getQuantity(),
                        order.getTotalPrice(),
                        order.getStatus().name()
                ))
                .toList();
    }

    @GetMapping("/student/order/{id}/tracking")
    public Map<String, Object> getTracking(@PathVariable Long id) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        Map<String, Object> response = new HashMap<>();
        response.put("status", order.getStatus().name());
        response.put("latitude", order.getDeliveryLatitude());
        response.put("longitude", order.getDeliveryLongitude());

        return response;
    }

    // ================= PROVIDER =================

    @PutMapping("/provider/order/{id}/prepare")
    public String markPreparing(@PathVariable Long id,
                                Authentication authentication) {

        Order order = validateProviderOrder(id, authentication);

        if (order.getStatus() != OrderStatus.PLACED) {
            return "Order must be PLACED first";
        }

        order.setStatus(OrderStatus.PREPARING);
        orderRepository.save(order);

        notifyStudent(order);

        return "Order marked PREPARING";
    }

    @PutMapping("/provider/order/{id}/ready")
    public String markReady(@PathVariable Long id,
                            Authentication authentication) {

        Order order = validateProviderOrder(id, authentication);

        if (order.getStatus() != OrderStatus.PREPARING) {
            return "Order must be PREPARING";
        }

        order.setStatus(OrderStatus.READY);
        orderRepository.save(order);

        notifyStudent(order);

        return "Order marked READY";
    }

    @GetMapping("/provider/orders")
    public List<OrderResponse> getProviderOrders(Authentication authentication) {

        User provider = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Provider not found"));

        return orderRepository.findByProvider(provider)
                .stream()
                .map(order -> new OrderResponse(
                        order.getId(),
                        order.getStudent().getName(),
                        order.getFood().getName(),
                        order.getQuantity(),
                        order.getTotalPrice(),
                        order.getStatus().name()
                ))
                .toList();
    }

    // ================= DELIVERY =================

    @GetMapping("/delivery/available-orders")
    public List<OrderResponse> getAvailableOrders() {

        return orderRepository.findByStatus(OrderStatus.READY)
                .stream()
                .map(order -> new OrderResponse(
                        order.getId(),
                        order.getStudent().getName(),
                        order.getFood().getName(),
                        order.getQuantity(),
                        order.getTotalPrice(),
                        order.getStatus().name()
                ))
                .toList();
    }

    @Transactional
    @PutMapping("/delivery/order/{id}/accept")
    public String acceptOrder(@PathVariable Long id,
                              Authentication authentication) {

        User deliveryPartner = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Delivery partner not found"));

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (order.getStatus() != OrderStatus.READY) {
            return "Order not ready";
        }

        if (order.getDeliveryPartner() != null) {
            return "Already assigned";
        }

        order.setDeliveryPartner(deliveryPartner);
        orderRepository.save(order);

        notifyStudent(order);

        return "Order accepted";
    }

    @PutMapping("/delivery/order/{id}/pickup")
    public String markPickedUp(@PathVariable Long id,
                               Authentication authentication) {

        Order order = validateDeliveryOrder(id, authentication);

        if (order.getStatus() != OrderStatus.READY) {
            return "Order must be READY";
        }

        order.setStatus(OrderStatus.PICKED_UP);
        orderRepository.save(order);

        notifyStudent(order);

        return "Order PICKED_UP";
    }

    @PutMapping("/delivery/order/{id}/deliver")
    public String markDelivered(@PathVariable Long id,
                                Authentication authentication) {

        User deliveryPartner = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Delivery partner not found"));

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (order.getDeliveryPartner() == null ||
            !order.getDeliveryPartner().getId().equals(deliveryPartner.getId())) {
            return "Not assigned";
        }

        if (order.getStatus() != OrderStatus.PICKED_UP) {
            return "Must PICK_UP first";
        }

        // 🔥 IMPORTANT FIX
        order.setDeliveryEarning(30.0);   // earning per delivery

        order.setStatus(OrderStatus.DELIVERED);

        orderRepository.save(order);

        return "Order DELIVERED";
    }

    @PutMapping("/delivery/order/{id}/location")
    public String updateLocation(@PathVariable Long id,
                                 @RequestParam Double lat,
                                 @RequestParam Double lng,
                                 Authentication authentication) {

        Order order = validateDeliveryOrder(id, authentication);

        order.setDeliveryLatitude(lat);
        order.setDeliveryLongitude(lng);
        orderRepository.save(order);

        // 🔥 Send full tracking data
        Map<String, Object> trackingData = new HashMap<>();
        trackingData.put("status", order.getStatus().name());
        trackingData.put("latitude", lat);
        trackingData.put("longitude", lng);

        messagingTemplate.convertAndSend(
                "/topic/order/" + order.getStudent().getId(),
                trackingData
        );

        return "Live location updated";
    }
    @GetMapping("/provider/revenue")
    public ProviderRevenueResponse getProviderRevenue(Authentication authentication) {

        User provider = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Provider not found"));

        Long providerId = provider.getId();

        Double totalRevenue = orderRepository.getTotalRevenue(providerId);
        Long completedOrders = orderRepository.getCompletedOrders(providerId);
        Double pendingRevenue = orderRepository.getPendingRevenue(providerId);
        Double todayRevenue = orderRepository.getTodayRevenue(
                providerId,
                LocalDateTime.now().withHour(0).withMinute(0).withSecond(0)
        );

        return new ProviderRevenueResponse(
                totalRevenue == null ? 0 : totalRevenue,
                completedOrders == null ? 0 : completedOrders,
                pendingRevenue == null ? 0 : pendingRevenue,
                todayRevenue == null ? 0 : todayRevenue
        );
    }
    @GetMapping("/delivery/earnings")
    public DeliveryEarningsResponse getDeliveryEarnings(Authentication authentication) {

        User delivery = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Delivery partner not found"));

        Long deliveryId = delivery.getId();

        Double total = orderRepository.getTotalDeliveryEarnings(deliveryId);
        Long completed = orderRepository.getCompletedDeliveries(deliveryId);
        Double today = orderRepository.getTodayDeliveryEarnings(
                deliveryId,
                LocalDateTime.now().withHour(0).withMinute(0).withSecond(0)
        );

        return new DeliveryEarningsResponse(
                total == null ? 0 : total,
                completed == null ? 0 : completed,
                today == null ? 0 : today
        );
    }

    // ================= HELPER METHODS =================

    private Order validateProviderOrder(Long id, Authentication authentication) {
        User provider = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Provider not found"));

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (!order.getProvider().getId().equals(provider.getId())) {
            throw new RuntimeException("Not authorized");
        }

        return order;
    }

    private Order validateDeliveryOrder(Long id, Authentication authentication) {
        User deliveryPartner = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Delivery partner not found"));

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (order.getDeliveryPartner() == null ||
                !order.getDeliveryPartner().getId().equals(deliveryPartner.getId())) {
            throw new RuntimeException("Not assigned");
        }

        return order;
    }

    private void notifyStudent(Order order) {
        messagingTemplate.convertAndSend(
                "/topic/order/" + order.getStudent().getId(),
                order.getStatus().name()
        );
    }
}