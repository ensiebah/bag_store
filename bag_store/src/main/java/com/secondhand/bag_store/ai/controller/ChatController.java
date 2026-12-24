package com.secondhand.bag_store.ai.controller;

import com.secondhand.bag_store.ai.dto.ChatMessageRequest;
import com.secondhand.bag_store.ai.dto.ChatMessageResponse;
import com.secondhand.bag_store.ai.dto.ChatSessionRequest;
import com.secondhand.bag_store.ai.dto.ChatSessionResponse;
import com.secondhand.bag_store.ai.service.ChatService;
import com.secondhand.bag_store.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;
    private final UserService userService;

    public ChatController(
            ChatService chatService,
            UserService userService
    ) {

        this.chatService =
                chatService;

        this.userService =
                userService;
    }

    private Long currentUserId(
            Authentication authentication
    ) {

        return userService
                .getUserByEmail(
                        authentication.getName()
                )
                .getId();
    }

    @PostMapping("/sessions")
    public ResponseEntity<ChatSessionResponse> createSession(
            Authentication authentication,
            @Valid @RequestBody ChatSessionRequest request
    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        chatService.createSession(
                                currentUserId(authentication),
                                request
                        )
                );
    }

    @GetMapping("/sessions")
    public ResponseEntity<List<ChatSessionResponse>> getSessions(
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                chatService.getUserSessions(
                        currentUserId(authentication)
                )
        );
    }

    @GetMapping("/sessions/{sessionId}")
    public ResponseEntity<ChatSessionResponse> getSession(
            Authentication authentication,
            @PathVariable Long sessionId
    ) {

        return ResponseEntity.ok(
                chatService.getSession(
                        currentUserId(authentication),
                        sessionId
                )
        );
    }

    @PostMapping("/sessions/{sessionId}/messages")
    public ResponseEntity<ChatMessageResponse> sendMessage(
            Authentication authentication,
            @PathVariable Long sessionId,
            @Valid @RequestBody ChatMessageRequest request
    ) {

        return ResponseEntity.ok(
                chatService.sendMessage(
                        currentUserId(authentication),
                        sessionId,
                        request
                )
        );
    }

    @GetMapping("/sessions/{sessionId}/messages")
    public ResponseEntity<List<ChatMessageResponse>> getMessages(
            Authentication authentication,
            @PathVariable Long sessionId
    ) {

        return ResponseEntity.ok(
                chatService.getMessages(
                        currentUserId(authentication),
                        sessionId
                )
        );
    }
}