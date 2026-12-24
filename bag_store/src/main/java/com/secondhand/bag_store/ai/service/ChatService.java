package com.secondhand.bag_store.ai.service;

import com.secondhand.bag_store.ai.dto.ChatMessageRequest;
import com.secondhand.bag_store.ai.dto.ChatMessageResponse;
import com.secondhand.bag_store.ai.dto.ChatSessionRequest;
import com.secondhand.bag_store.ai.dto.ChatSessionResponse;
import com.secondhand.bag_store.ai.entity.ChatMessage;
import com.secondhand.bag_store.ai.entity.ChatSession;
import com.secondhand.bag_store.ai.repository.ChatMessageRepository;
import com.secondhand.bag_store.ai.repository.ChatSessionRepository;
import com.secondhand.bag_store.common.exception.BadRequestException;
import com.secondhand.bag_store.common.exception.ResourceNotFoundException;
import com.secondhand.bag_store.user.entity.User;
import com.secondhand.bag_store.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.secondhand.bag_store.common.exception.BadRequestException;
import com.secondhand.bag_store.common.exception.ResourceNotFoundException;
import java.util.List;

@Service
@Transactional
public class ChatService {

    private final ChatSessionRepository sessionRepository;
    private final ChatMessageRepository messageRepository;
    private final UserRepository userRepository;
    private final StoreContextService contextService;
    private final AiClientService aiClientService;


    public ChatService(
            ChatSessionRepository sessionRepository,
            ChatMessageRepository messageRepository,
            UserRepository userRepository,
            StoreContextService contextService,
            AiClientService aiClientService
    ) {

        this.sessionRepository =
                sessionRepository;

        this.messageRepository =
                messageRepository;

        this.userRepository =
                userRepository;

        this.contextService =
                contextService;

        this.aiClientService =
                aiClientService;
    }

    public ChatSessionResponse createSession(
            Long userId,
            ChatSessionRequest request
    ) {

        User user =
                userRepository.findById(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "کاربر پیدا نشد"
                                )
                        );

        ChatSession session =
                new ChatSession();

        String title =
                request.getTitle();

        if (title == null
                || title.isBlank()) {

            title =
                    "New chat";
        }

        session.setTitle(
                title.trim()
        );

        session.setUser(user);

        ChatSession saved =
                sessionRepository.save(session);

        return mapSessionToResponse(
                saved
        );
    }

    @Transactional(readOnly = true)
    public List<ChatSessionResponse> getUserSessions(
            Long userId
    ) {

        return sessionRepository
                .findByUserIdOrderByCreatedAtDesc(
                        userId
                )
                .stream()
                .map(this::mapSessionToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ChatSessionResponse getSession(
            Long userId,
            Long sessionId
    ) {

        ChatSession session =
                getOwnedSession(
                        userId,
                        sessionId
                );

        return mapSessionToResponse(
                session
        );
    }

    public ChatMessageResponse sendMessage(
            Long userId,
            Long sessionId,
            ChatMessageRequest request
    ) {

        ChatSession session =
                getOwnedSession(
                        userId,
                        sessionId
                );

        if (request == null
                || request.getContent() == null
                || request.getContent().isBlank()) {

            throw new BadRequestException(
                    "پیام نمی‌تواند خالی باشد"
            );
        }

        String userContent =
                request.getContent()
                        .trim();

        /*
         * Save user's message.
         */
        ChatMessage userMessage =
                new ChatMessage();

        userMessage.setSenderType(
                ChatMessage.SenderType.USER
        );

        userMessage.setContent(
                userContent
        );

        userMessage.setSession(
                session
        );

        messageRepository.save(
                userMessage
        );

        /*
         * Store-level context is still useful for
         * policies and general information.
         *
         * Product-specific and order-specific data
         * can now be fetched dynamically by tools.
         */
        String storeContext =
                contextService.buildContext(
                        userId
                );

        String conversation =
                buildConversation(
                        session.getId()
                );

        String instructions =
                buildSystemInstructions();

        String input =
                """
                STORE CONTEXT:
                %s
    
                CONVERSATION HISTORY:
                %s
    
                USER MESSAGE:
                %s
                """.formatted(
                        storeContext,
                        conversation,
                        userContent
                );

        String aiContent =
                aiClientService.generateResponse(
                        instructions,
                        input,
                        userId
                );

        ChatMessage aiMessage =
                new ChatMessage();

        aiMessage.setSenderType(
                ChatMessage.SenderType.AI
        );

        aiMessage.setContent(
                aiContent
        );

        aiMessage.setSession(
                session
        );

        ChatMessage savedAiMessage =
                messageRepository.save(
                        aiMessage
                );

        return mapMessageToResponse(
                savedAiMessage
        );
    }
    @Transactional(readOnly = true)
    public List<ChatMessageResponse> getMessages(
            Long userId,
            Long sessionId
    ) {

        getOwnedSession(
                userId,
                sessionId
        );

        return messageRepository
                .findBySessionIdOrderByCreatedAtAsc(
                        sessionId
                )
                .stream()
                .map(this::mapMessageToResponse)
                .toList();
    }

    private ChatSession getOwnedSession(
            Long userId,
            Long sessionId
    ) {

        return sessionRepository
                .findByIdAndUserId(
                        sessionId,
                        userId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "جلسه گفتگو پیدا نشد"
                        )
                );
    }

    private String buildConversation(
            Long sessionId
    ) {

        List<ChatMessage> messages =
                messageRepository
                        .findBySessionIdOrderByCreatedAtAsc(
                                sessionId
                        );

        /*
         * Do not send an unlimited conversation
         * to the model.
         *
         * Keep the latest 12 messages.
         */
        int start =
                Math.max(
                        0,
                        messages.size() - 12
                );

        StringBuilder conversation =
                new StringBuilder();

        for (int i = start;
             i < messages.size();
             i++) {

            ChatMessage message =
                    messages.get(i);

            conversation.append(
                    message.getSenderType()
            );

            conversation.append(
                    ": "
            );

            conversation.append(
                    message.getContent()
            );

            conversation.append(
                    "\n"
            );
        }

        return conversation.toString();
    }

    private String buildSystemInstructions() {

        return """
            You are the AI shopping assistant for an online bag store.

            YOUR JOB:
            Help customers find, compare and purchase bags.

            AVAILABLE TOOLS:

            1. search_products
            Use this for:
            - exact product searches
            - searching by name
            - category
            - color
            - brand
            - price
            - material
            - stock

            2. recommend_products
            Use this when:
            - the user asks "what do you recommend?"
            - the user asks which bag is better
            - the user describes a need
            - the user gives a budget and asks for options
            - the user wants to compare suitable products

            3. get_my_order_status
            Use this for the authenticated user's order status.

            IMPORTANT RULES:

            - Never invent products.
            - Never invent prices.
            - Never invent stock.
            - Never invent discounts.
            - Never invent order status.
            - Never reveal another customer's information.
            - Never expose internal database IDs.
            - Use tools when real store information is needed.
            - If no suitable product exists, say so honestly.
            - When recommending products, explain briefly why each
              recommendation fits the user's requirements.
            - Prefer products with higher rating when other conditions
              are comparable.
            - Never claim that a product is the "best" objectively.
              Say that it is the best match based on the available data.
            - Answer in the same language as the user.
            - Keep answers concise and useful.
            """;
    }

    private String createTitle(
            String message
    ) {

        String cleaned =
                message
                        .replaceAll(
                                "\\s+",
                                " "
                        )
                        .trim();

        if (cleaned.length() <= 40) {
            return cleaned;
        }

        return cleaned.substring(
                0,
                40
        ).trim() + "...";
    }

    private ChatSessionResponse mapSessionToResponse(
            ChatSession session
    ) {

        ChatSessionResponse response =
                new ChatSessionResponse();

        response.setId(
                session.getId()
        );

        response.setTitle(
                session.getTitle()
        );

        response.setCreatedAt(
                session.getCreatedAt()
        );

        List<ChatMessageResponse> messages =
                messageRepository
                        .findBySessionIdOrderByCreatedAtAsc(
                                session.getId()
                        )
                        .stream()
                        .map(this::mapMessageToResponse)
                        .toList();

        response.setMessages(
                messages
        );

        return response;
    }

    private ChatMessageResponse mapMessageToResponse(
            ChatMessage message
    ) {

        ChatMessageResponse response =
                new ChatMessageResponse();

        response.setId(
                message.getId()
        );

        response.setSenderType(
                message.getSenderType()
        );

        response.setContent(
                message.getContent()
        );

        response.setCreatedAt(
                message.getCreatedAt()
        );

        return response;
    }


}