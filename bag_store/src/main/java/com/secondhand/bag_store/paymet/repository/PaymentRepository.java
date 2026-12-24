package com.secondhand.bag_store.paymet.repository;
import com.secondhand.bag_store.paymet.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
public interface PaymentRepository extends JpaRepository<Payment , Long>{
    Optional<Payment> findByOrderId(Long orderId);
    Optional<Payment> findByAuthority(String authority);
}
