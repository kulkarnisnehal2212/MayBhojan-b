package com.maybhojan.dto;

public class StudentOrderResponse {

    private Long orderId;
    private String foodName;
    private Integer quantity;
    private Double totalPrice;
    private String status;

    public StudentOrderResponse(Long orderId,
                                String foodName,
                                Integer quantity,
                                Double totalPrice,
                                String status) {
        this.orderId = orderId;
        this.foodName = foodName;
        this.quantity = quantity;
        this.totalPrice = totalPrice;
        this.status = status;
    }

    public Long getOrderId() { return orderId; }
    public String getFoodName() { return foodName; }
    public Integer getQuantity() { return quantity; }
    public Double getTotalPrice() { return totalPrice; }
    public String getStatus() { return status; }
}