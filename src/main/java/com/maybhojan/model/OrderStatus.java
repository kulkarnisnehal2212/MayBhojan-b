package com.maybhojan.model;

public enum OrderStatus {

    // ===== PAYMENT STATES =====
    PAYMENT_PENDING,      // Online payment started but not confirmed
    PAYMENT_FAILED,       // Payment attempt failed

    // ===== ORDER FLOW =====
    PLACED,               // Order confirmed (COD or paid online)
    PREPARING,
    READY,
    PICKED_UP,
    DELIVERED,

    // ===== TERMINATION =====
    CANCELLED
}