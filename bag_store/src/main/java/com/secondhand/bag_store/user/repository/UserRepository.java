package com.secondhand.bag_store.user.repository;
import com.secondhand.bag_store.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User , Long> {
    // Used at login: find the account matching this email.
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email) ;

    boolean existsByPhone(String phone) ;
}
