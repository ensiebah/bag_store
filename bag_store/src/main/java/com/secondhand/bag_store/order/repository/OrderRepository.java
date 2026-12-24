package com.secondhand.bag_store.order.repository;

import com.secondhand.bag_store.order.entity.Order;
import com.secondhand.bag_store.order.entity.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface OrderRepository
        extends JpaRepository<Order, Long> {

    Optional<Order> findByOrderNumber(
            String orderNumber
    );

    boolean existsByOrderNumber(
            String orderNumber
    );

    Page<Order> findByUserId(
            Long userId,
            Pageable pageable
    );

    Page<Order> findByStatus(
            OrderStatus status,
            Pageable pageable
    );

    Page<Order> findByOrderNumberContainingIgnoreCase(
            String orderNumber,
            Pageable pageable
    );

    // Derived query - Spring Data builds the implementation itself
    // from the method name. Used on the admin dashboard to show how
    // many orders are sitting in each status.
    long countByStatus(OrderStatus status);

    // Revenue = money actually earned from products. PENDING_PAYMENT
    // orders haven't been paid yet and CANCELLED ones never will be -
    // both would inflate the number if included. shippingCost is
    // deliberately excluded too: it's money collected to cover
    // delivery, not store revenue, and discountAmount is subtracted
    // since that part was never actually charged.
    @Query(
            "SELECT COALESCE(SUM(o.subtotal - o.discountAmount), 0) " +
            "FROM Order o " +
            "WHERE o.status NOT IN :excludedStatuses"
    )
    BigDecimal sumRevenue(
            @Param("excludedStatuses") List<OrderStatus> excludedStatuses
    );
}