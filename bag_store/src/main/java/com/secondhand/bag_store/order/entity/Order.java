package com.secondhand.bag_store.order.entity;
import com.secondhand.bag_store.common.entity.BaseEntity;
import com.secondhand.bag_store.user.entity.User;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "orders",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_order_number", columnNames = "orderNumber")
        }
)
public class Order extends BaseEntity {

    @Column(nullable = false , length =  50)
    private String orderNumber ;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false , length = 30)
    private OrderStatus status = OrderStatus.PENDING_PAYMENT ;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal subtotal;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal shippingCost;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal discountAmount;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal totalAmount;

    // Snapshot of shipping address
    @Column(nullable = false, length = 100)
    private String shippingProvince;

    @Column(nullable = false, length = 100)
    private String shippingCity;

    @Column(nullable = false, length = 500)
    private String shippingAddress;

    @Column(nullable = false, length = 20)
    private String shippingPostalCode;

    @Column(length = 50)
    private String shippingBuildingNumber;

    @Column(length = 50)
    private String shippingUnit;

    @Column(length = 20)
    private String recipientPhone;

    @Column(length = 50)
    private String couponCode;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToMany(
            mappedBy = "order",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<OrderItem> items = new ArrayList<>() ;

    public String getCouponCode() {
        return couponCode;
    }

    public void setCouponCode(String couponCode) {
        this.couponCode = couponCode;
    }

    public Order() {
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public BigDecimal getShippingCost() {
        return shippingCost;
    }

    public void setShippingCost(BigDecimal shippingCost) {
        this.shippingCost = shippingCost;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(BigDecimal discountAmount) {
        this.discountAmount = discountAmount;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getShippingProvince() {
        return shippingProvince;
    }

    public void setShippingProvince(String shippingProvince) {
        this.shippingProvince = shippingProvince;
    }

    public String getShippingCity() {
        return shippingCity;
    }

    public void setShippingCity(String shippingCity) {
        this.shippingCity = shippingCity;
    }

    public String getShippingAddress() {
        return shippingAddress;
    }

    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }

    public String getShippingPostalCode() {
        return shippingPostalCode;
    }

    public void setShippingPostalCode(String shippingPostalCode) {
        this.shippingPostalCode = shippingPostalCode;
    }

    public String getShippingBuildingNumber() {
        return shippingBuildingNumber;
    }

    public void setShippingBuildingNumber(String shippingBuildingNumber) {
        this.shippingBuildingNumber = shippingBuildingNumber;
    }

    public String getShippingUnit() {
        return shippingUnit;
    }

    public void setShippingUnit(String shippingUnit) {
        this.shippingUnit = shippingUnit;
    }

    public String getRecipientPhone() {
        return recipientPhone;
    }

    public void setRecipientPhone(String recipientPhone) {
        this.recipientPhone = recipientPhone;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
    }

    /**
     * "کیف دوشی مشکی (رنگ: مشکی) و ۲ کالای دیگر" - a human-readable
     * summary used in order notifications, instead of just the order
     * number. A customer recognizes what they bought far faster than
     * a reference code.
     */
    public String getItemsSummary() {

        if (items == null || items.isEmpty()) {
            return "";
        }

        OrderItem first = items.get(0);

        StringBuilder summary =
                new StringBuilder(first.getProductName());

        if (first.getVariant() != null) {

            String color = first.getVariant().getColor();
            String size = first.getVariant().getSize();

            StringBuilder attrs = new StringBuilder();

            if (color != null && !color.isBlank()) {
                attrs.append("رنگ: ").append(color);
            }

            if (size != null && !size.isBlank()) {
                if (attrs.length() > 0) attrs.append("، ");
                attrs.append("سایز: ").append(size);
            }

            if (attrs.length() > 0) {
                summary.append(" (").append(attrs).append(")");
            }
        }

        if (items.size() > 1) {
            summary.append(" و ")
                    .append(items.size() - 1)
                    .append(" کالای دیگر");
        }

        return summary.toString();
    }
}
