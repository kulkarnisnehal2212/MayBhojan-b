package com.maybhojan.dto;

public class ProviderRevenueResponse {

    private Double totalRevenue;
    private Long completedOrders;
    private Double pendingRevenue;
    private Double todayRevenue;

    public ProviderRevenueResponse(Double totalRevenue,
                                   Long completedOrders,
                                   Double pendingRevenue,
                                   Double todayRevenue) {
        this.totalRevenue = totalRevenue;
        this.completedOrders = completedOrders;
        this.pendingRevenue = pendingRevenue;
        this.todayRevenue = todayRevenue;
    }

    public Double getTotalRevenue() { return totalRevenue; }
    public Long getCompletedOrders() { return completedOrders; }
    public Double getPendingRevenue() { return pendingRevenue; }
    public Double getTodayRevenue() { return todayRevenue; }
}