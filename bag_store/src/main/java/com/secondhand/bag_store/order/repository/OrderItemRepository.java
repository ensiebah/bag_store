package com.secondhand.bag_store.order.repository;
import com.secondhand.bag_store.order.entity.OrderItem;
import com.secondhand.bag_store.order.entity.OrderStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem , Long>{
    // In practice you'll usually reach these through order.getItems() since
    // Order -> OrderItem is a normal @OneToMany, but having this available
    // is handy for one-off lookups without loading the whole Order.
    List<OrderItem> findByOrderId(Long orderId);

    // Admin dashboard: best-selling products by total quantity ORDERED
    // AND PAID FOR. FIX: this used to count every OrderItem regardless
    // of its order's status, which meant an item sitting in a
    // PENDING_PAYMENT order (never actually paid) counted the same as
    // a real sale - so 2 unpaid orders + 1 real sale showed as "3
    // sold". Now it only counts orders that represent an actual
    // completed/in-progress sale.
    @Query(
            "SELECT oi.productName, SUM(oi.quantity) " +
            "FROM OrderItem oi " +
            "WHERE oi.order.status NOT IN :excludedStatuses " +
            "GROUP BY oi.productName " +
            "ORDER BY SUM(oi.quantity) DESC"
    )
    List<Object[]> findTopSellingProducts(
            @Param("excludedStatuses") List<OrderStatus> excludedStatuses,
            Pageable pageable
    );
}
