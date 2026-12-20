
package com.mentorplatform.security;

import com.mentorplatform.entity.MentorshipSession;
import com.mentorplatform.repository.MentorshipSessionRepository;

import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.UUID;

@Component
public class WebSocketAuthChannelInterceptor
        implements ChannelInterceptor {

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;
    private final MentorshipSessionRepository sessionRepository;
    private final ObjectMapper objectMapper;

    private static final Set<String> ALLOWED_VIDEO_SIGNALS = Set.of(
            "OFFER",
            "ANSWER",
            "ICE_CANDIDATE",
            "END_CALL"
    );

    public WebSocketAuthChannelInterceptor(
            JwtService jwtService,
            CustomUserDetailsService userDetailsService,
            MentorshipSessionRepository sessionRepository,
            ObjectMapper objectMapper
    ) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
        this.sessionRepository = sessionRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Message<?> preSend(
            Message<?> message,
            MessageChannel channel
    ) {

        StompHeaderAccessor accessor =
                MessageHeaderAccessor.getAccessor(
                        message,
                        StompHeaderAccessor.class
                );

        if (accessor == null) {
            throw new AccessDeniedException(
                    "Invalid STOMP message headers"
            );
        }

        StompCommand command = accessor.getCommand();

        if (command == null) {
            return message;
        }

        if (command == StompCommand.CONNECT) {
            authenticateConnection(accessor);
        }

        if (command == StompCommand.SUBSCRIBE) {
            validateSubscription(accessor);
        }

        if (command == StompCommand.SEND) {
            validateMessage(accessor, message);
        }

        return message;
    }

    // ==========================================
    // WEBSOCKET JWT AUTHENTICATION
    // ==========================================

    private void authenticateConnection(
            StompHeaderAccessor accessor
    ) {

        String authHeader =
                accessor.getFirstNativeHeader("Authorization");

        if (authHeader == null ||
                !authHeader.startsWith("Bearer ")) {

            throw new AccessDeniedException(
                    "Missing WebSocket authentication token"
            );
        }

        String token = authHeader.substring(7);

        try {
            String email = jwtService.extractEmail(token);

            if (email == null) {
                throw new AccessDeniedException("Invalid token");
            }

            UserDetails userDetails =
                    userDetailsService.loadUserByUsername(email);

            if (!jwtService.isTokenValid(
                    token,
                    userDetails.getUsername()
            )) {
                throw new AccessDeniedException("Invalid token");
            }

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );

            accessor.setUser(authentication);

        } catch (Exception exception) {

            throw new AccessDeniedException(
                    "WebSocket authentication failed",
                    exception
            );
        }
    }

    // ==========================================
    // SUBSCRIPTION VALIDATION
    // ==========================================

    private void validateSubscription(
            StompHeaderAccessor accessor
    ) {

        String destination = accessor.getDestination();

        if (destination == null ||
                !destination.startsWith("/topic/session/")) {

            throw new AccessDeniedException(
                    "Subscription destination is not allowed"
            );
        }

        String[] parts = destination.split("/");

        if (parts.length < 4 || parts.length > 5) {
            throw new AccessDeniedException(
                    "Invalid session subscription"
            );
        }

        UUID sessionId;

        try {
            sessionId = UUID.fromString(parts[3]);
        } catch (IllegalArgumentException exception) {
            throw new AccessDeniedException(
                    "Invalid session ID",
                    exception
            );
        }

        if (parts.length == 5 &&
                !parts[4].equals("chat") &&
                !parts[4].equals("video")) {

            throw new AccessDeniedException(
                    "Invalid session topic"
            );
        }

        validateSessionParticipant(accessor, sessionId);
    }

    // ==========================================
    // MESSAGE VALIDATION
    // ==========================================

    private void validateMessage(
            StompHeaderAccessor accessor,
            Message<?> message
    ) {

        String destination = accessor.getDestination();

        if (destination == null) {
            throw new AccessDeniedException(
                    "Message destination is required"
            );
        }

        boolean isVideoSignal =
                destination.equals("/app/video/signal");

        boolean allowedDestination =
                destination.equals("/app/code") ||
                        destination.equals("/app/chat") ||
                        isVideoSignal;

        if (!allowedDestination) {
            throw new AccessDeniedException(
                    "Message destination is not allowed"
            );
        }

        try {
            Object payload = message.getPayload();

            String json;

            if (payload instanceof byte[] bytes) {
                json = new String(
                        bytes,
                        StandardCharsets.UTF_8
                );
            } else {
                json = payload.toString();
            }

            JsonNode node = objectMapper.readTree(json);

            if (node == null ||
                    !node.hasNonNull("sessionId")) {

                throw new AccessDeniedException(
                        "Session ID is required"
                );
            }

            UUID sessionId = UUID.fromString(
                    node.get("sessionId").asText()
            );

            // Validate authenticated session participant.
            validateSessionParticipant(
                    accessor,
                    sessionId
            );

            // Additional video signaling validation.
            if (isVideoSignal) {
                validateVideoSignal(node);
            }

        } catch (AccessDeniedException exception) {

            throw exception;

        } catch (Exception exception) {

            throw new AccessDeniedException(
                    "Invalid session message",
                    exception
            );
        }
    }

    // ==========================================
    // VIDEO SIGNAL VALIDATION
    // ==========================================

    private void validateVideoSignal(JsonNode node) {

        if (!node.hasNonNull("type")) {
            throw new AccessDeniedException(
                    "Video signal type is required"
            );
        }

        String type = node.get("type").asText();

        if (!ALLOWED_VIDEO_SIGNALS.contains(type)) {
            throw new AccessDeniedException(
                    "Invalid video signal type"
            );
        }

        if ("OFFER".equals(type) ||
                "ANSWER".equals(type)) {

            if (!node.hasNonNull("sdp")) {
                throw new AccessDeniedException(
                        "Session description is required"
                );
            }
        }

        if ("ICE_CANDIDATE".equals(type)) {

            if (!node.hasNonNull("candidate")) {
                throw new AccessDeniedException(
                        "ICE candidate is required"
                );
            }
        }
    }

    // ==========================================
    // SESSION PARTICIPANT VALIDATION
    // ==========================================

    private void validateSessionParticipant(
            StompHeaderAccessor accessor,
            UUID sessionId
    ) {

        if (accessor.getUser() == null) {
            throw new AccessDeniedException(
                    "Authentication required"
            );
        }

        String email = accessor.getUser().getName();

        MentorshipSession session =
                sessionRepository.findById(sessionId)
                        .orElseThrow(() ->
                                new AccessDeniedException(
                                        "Session not found"
                                )
                        );

        boolean isMentor =
                session.getMentor()
                        .getEmail()
                        .equalsIgnoreCase(email);

        boolean isStudent =
                session.getStudent() != null &&
                        session.getStudent()
                                .getEmail()
                                .equalsIgnoreCase(email);

        if (!isMentor && !isStudent) {
            throw new AccessDeniedException(
                    "You are not a participant in this session"
            );
        }
    }
}
