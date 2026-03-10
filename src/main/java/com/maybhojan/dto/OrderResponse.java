package com.maybhojan.dto;

public class OrderResponse {

    private Long orderId;
    private String studentName;
    private String foodName;
    private Integer quantity;
    private Double totalPrice;
    private String status;

    public OrderResponse(Long orderId,
                                 String studentName,
                                 String foodName,
                                 Integer quantity,
                                 Double totalPrice,
                                 String status) {
        this.orderId = orderId;
        this.studentName = studentName;
        this.foodName = foodName;
        this.quantity = quantity;
        this.totalPrice = totalPrice;
        this.status = status;
    }

    public Long getOrderId() { return orderId; }
    public String getStudentName() { return studentName; }
    public String getFoodName() { return foodName; }
    public Integer getQuantity() { return quantity; }
    public Double getTotalPrice() { return totalPrice; }
    public String getStatus() { return status; }
}