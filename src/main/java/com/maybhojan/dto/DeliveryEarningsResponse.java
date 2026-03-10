package com.maybhojan.dto;

public class DeliveryEarningsResponse {

    private Double totalEarnings;
    private Long completedDeliveries;
    private Double todayEarnings;

    public DeliveryEarningsResponse(Double totalEarnings,
                                    Long completedDeliveries,
                                    Double todayEarnings) {
        this.totalEarnings = totalEarnings;
        this.completedDeliveries = completedDeliveries;
        this.todayEarnings = todayEarnings;
    }

    public Double getTotalEarnings() { return totalEarnings; }
    public Long getCompletedDeliveries() { return completedDeliveries; }
    public Double getTodayEarnings() { return todayEarnings; }
}