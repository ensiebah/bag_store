package com.secondhand.bag_store.user.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * What GET /api/admin/dashboard returns. ordersByStatus keys are the
 * OrderStatus enum names (e.g. "PAID", "SHIPPED") so the frontend can
 * look values up directly without guessing casing.
 */
public class DashboardStatsResponse {

    private BigDecimal totalRevenue;
    private long totalOrders;
    private long totalUsers;
    private long totalProducts;
    private Map<String, Long> ordersByStatus;
    private List<TopProduct> topProducts;

    public DashboardStatsResponse() {
    }

    public DashboardStatsResponse(
            BigDecimal totalRevenue,
            long totalOrders,
            long totalUsers,
            long totalProducts,
            Map<String, Long> ordersByStatus,
            List<TopProduct> topProducts
    ) {
        this.totalRevenue = totalRevenue;
        this.totalOrders = totalOrders;
        this.totalUsers = totalUsers;
        this.totalProducts = totalProducts;
        this.ordersByStatus = ordersByStatus;
        this.topProducts = topProducts;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(BigDecimal totalRevenue) {
        this.totalRevenue = totalRevenue;
    }

    public long getTotalOrders() {
        return totalOrders;
    }

    public void setTotalOrders(long totalOrders) {
        this.totalOrders = totalOrders;
    }

    public long getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(long totalUsers) {
        this.totalUsers = totalUsers;
    }

    public long getTotalProducts() {
        return totalProducts;
    }

    public void setTotalProducts(long totalProducts) {
        this.totalProducts = totalProducts;
    }

    public Map<String, Long> getOrdersByStatus() {
        return ordersByStatus;
    }

    public void setOrdersByStatus(Map<String, Long> ordersByStatus) {
        this.ordersByStatus = ordersByStatus;
    }

    public List<TopProduct> getTopProducts() {
        return topProducts;
    }

    public void setTopProducts(List<TopProduct> topProducts) {
        this.topProducts = topProducts;
    }

    public static class TopProduct {

        private String productName;
        private long quantitySold;

        public TopProduct() {
        }

        public TopProduct(String productName, long quantitySold) {
            this.productName = productName;
            this.quantitySold = quantitySold;
        }

        public String getProductName() {
            return productName;
        }

        public void setProductName(String productName) {
            this.productName = productName;
        }

        public long getQuantitySold() {
            return quantitySold;
        }

        public void setQuantitySold(long quantitySold) {
            this.quantitySold = quantitySold;
        }
    }
}
