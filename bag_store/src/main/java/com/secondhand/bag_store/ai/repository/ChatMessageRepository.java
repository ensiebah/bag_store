package com.secondhand.bag_store.ai.repository;

import com.secondhand.bag_store.ai.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    // The full conversation, oldest first, for rendering a chat session.
    List<ChatMessage> findBySessionIdOrderByCreatedAtAsc(Long sessionId);
}