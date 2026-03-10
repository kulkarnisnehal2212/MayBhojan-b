package com.maybhojan.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "student_id")
    private User student;

    @ManyToOne
    @JoinColumn(name = "provider_id")
    private User provider;

    @ManyToOne
    @JoinColumn(name = "delivery_partner_id")
    private User deliveryPartner;

    @ManyToOne
    @JoinColumn(name = "food_id")
    private Food food;

    private int quantity;
    private double totalPrice;

    @Version
    private Long version;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    private LocalDateTime createdAt;

    // ===== PAYMENT FIELDS =====
    private String paymentMethod; // COD or ONLINE
    private Boolean paymentCompleted;
    private String paymentReference;
    private LocalDateTime paymentExpiryTime;
    @Column(nullable = true)
    private Double deliveryLatitude;
    private Double deliveryEarning;
    @Column(nullable = true)
    private Double deliveryLongitude;
    // ===== CONSTRUCTOR =====
    public Order() {
        this.createdAt = LocalDateTime.now();
        this.paymentCompleted = false;
    }

    // ===== GETTERS & SETTERS =====

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getStudent() { return student; }
    public void setStudent(User student) { this.student = student; }

    public User getProvider() { return provider; }
    public void setProvider(User provider) { this.provider = provider; }

    public User getDeliveryPartner() { return deliveryPartner; }
    public void setDeliveryPartner(User deliveryPartner) { this.deliveryPartner = deliveryPartner; }

    public Food getFood() { return food; }
    public void setFood(Food food) { this.food = food; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }

    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }

    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public Boolean getPaymentCompleted() { return paymentCompleted; }
    public void setPaymentCompleted(Boolean paymentCompleted) { this.paymentCompleted = paymentCompleted; }

    public String getPaymentReference() { return paymentReference; }
    public void setPaymentReference(String paymentReference) { this.paymentReference = paymentReference; }

    public LocalDateTime getPaymentExpiryTime() { return paymentExpiryTime; }
    public void setPaymentExpiryTime(LocalDateTime paymentExpiryTime) { this.paymentExpiryTime = paymentExpiryTime; }

	public Double getDeliveryLatitude() {
		return deliveryLatitude;
	}

	public void setDeliveryLatitude(Double deliveryLatitude) {
		this.deliveryLatitude = deliveryLatitude;
	}

	public Double getDeliveryLongitude() {
		return deliveryLongitude;
	}

	public void setDeliveryLongitude(Double deliveryLongitude) {
		this.deliveryLongitude = deliveryLongitude;
	}

	public Double getDeliveryEarning() {
		return deliveryEarning;
	}

	public void setDeliveryEarning(Double deliveryEarning) {
		this.deliveryEarning = deliveryEarning;
	}
	

}