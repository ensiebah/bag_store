package com.secondhand.bag_store.coupon.repository;
import com.secondhand.bag_store.coupon.entity.CouponUsage;
import org.springframework.data.jpa.repository.JpaRepository;
public interface CouponUsageRepository extends JpaRepository<CouponUsage , Long>{
    // Enforces Coupon.perUserLimit: how many times has this user already
    // used this coupon?
    long countByCouponIdAndUserId(Long couponId, Long userId);


    // Since CouponUsage.order is @OneToOne, this also protects against
    // recording two usages for the same order.
    boolean existsByOrderId(Long orderId);
}
