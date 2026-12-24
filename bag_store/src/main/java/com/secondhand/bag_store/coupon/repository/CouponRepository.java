package com.secondhand.bag_store.coupon.repository;
import com.secondhand.bag_store.coupon.entity.Coupon;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
public interface CouponRepository extends JpaRepository<Coupon, Long> {
    Optional<Coupon> findByCode(String code);

    // What CouponService will actually call at checkout - combines the
    // lookup and the active check into one query instead of two.
    Optional<Coupon> findByCodeAndActiveTrue(String code);

    boolean existsByCode(String code);
}
