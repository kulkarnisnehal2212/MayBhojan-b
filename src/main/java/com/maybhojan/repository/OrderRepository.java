package com.maybhojan.repository;

import com.maybhojan.model.Order;
import com.maybhojan.model.OrderStatus;
import com.maybhojan.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

	List<Order> findByStudent(User student);

	List<Order> findByProvider(User provider);

	List<Order> findByStatus(OrderStatus status);
	@Query("SELECT SUM(o.totalPrice) FROM Order o WHERE o.provider.id = :providerId AND o.status = 'DELIVERED'")
	Double getTotalRevenue(@Param("providerId") Long providerId);

	@Query("SELECT COUNT(o) FROM Order o WHERE o.provider.id = :providerId AND o.status = 'DELIVERED'")
	Long getCompletedOrders(@Param("providerId") Long providerId);

	@Query("SELECT SUM(o.totalPrice) FROM Order o WHERE o.provider.id = :providerId AND o.status != 'DELIVERED'")
	Double getPendingRevenue(@Param("providerId") Long providerId);

	@Query("SELECT SUM(o.totalPrice) FROM Order o WHERE o.provider.id = :providerId AND o.status = 'DELIVERED' AND o.createdAt >= :startOfDay")
	Double getTodayRevenue(@Param("providerId") Long providerId,
	                       @Param("startOfDay") LocalDateTime startOfDay);
	@Query("SELECT SUM(o.deliveryEarning) FROM Order o WHERE o.deliveryPartner.id = :deliveryId AND o.status = 'DELIVERED'")
	Double getTotalDeliveryEarnings(@Param("deliveryId") Long deliveryId);

	@Query("SELECT COUNT(o) FROM Order o WHERE o.deliveryPartner.id = :deliveryId AND o.status = 'DELIVERED'")
	Long getCompletedDeliveries(@Param("deliveryId") Long deliveryId);

	@Query("SELECT SUM(o.deliveryEarning) FROM Order o WHERE o.deliveryPartner.id = :deliveryId AND o.status = 'DELIVERED' AND o.createdAt >= :startOfDay")
	Double getTodayDeliveryEarnings(@Param("deliveryId") Long deliveryId,
	                                @Param("startOfDay") LocalDateTime startOfDay);
}