package com.secondhand.bag_store.ai.repository;

import com.secondhand.bag_store.ai.entity.ChatSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ChatSessionRepository extends JpaRepository<ChatSession, Long> {

    List<ChatSession> findByUserIdOrderByCreatedAtDesc(Long userId);

    // Confirms a session belongs to the user asking for it, before letting
    // them read/post messages in it.
    Optional<ChatSession> findByIdAndUserId(Long id, Long userId);
}