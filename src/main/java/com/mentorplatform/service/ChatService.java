
package com.mentorplatform.service;

import com.mentorplatform.dto.request.ChatMessageRequest;
import com.mentorplatform.dto.response.ChatHistoryResponse;
import com.mentorplatform.dto.response.ChatMessageResponse;

import com.mentorplatform.entity.ChatMessage;
import com.mentorplatform.entity.MentorshipSession;
import com.mentorplatform.entity.User;

import com.mentorplatform.enums.SessionStatus;

import com.mentorplatform.repository.ChatMessageRepository;
import com.mentorplatform.repository.MentorshipSessionRepository;
import com.mentorplatform.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final MentorshipSessionRepository sessionRepository;
    private final UserRepository userRepository;

    public ChatService(
            ChatMessageRepository chatMessageRepository,
            MentorshipSessionRepository sessionRepository,
            UserRepository userRepository
    ) {
        this.chatMessageRepository = chatMessageRepository;
        this.sessionRepository = sessionRepository;
        this.userRepository = userRepository;
    }

    // ==========================================
    // SEND CHAT MESSAGE
    // ==========================================

    @Transactional
    public ChatMessageResponse sendMessage(
            String email,
            ChatMessageRequest request
    ) {

        User sender = getUserByEmail(email);

        MentorshipSession session = getSession(
                request.sessionId()
        );

        validateParticipant(sender, session);
        validateChatStatus(session);

        String content = request.content().trim();

        if (content.isEmpty() || content.length() > 2000) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Message must contain between 1 and 2000 characters"
            );
        }

        ChatMessage message = new ChatMessage();

        message.setSession(session);
        message.setSender(sender);
        message.setContent(content);

        ChatMessage savedMessage =
                chatMessageRepository.save(message);

        return mapResponse(savedMessage);
    }

    // ==========================================
    // GET CHAT HISTORY
    // ==========================================

    @Transactional(readOnly = true)
    public ChatHistoryResponse getChatHistory(
            String email,
            UUID sessionId
    ) {

        User currentUser = getUserByEmail(email);

        MentorshipSession session = getSession(sessionId);

        validateParticipant(currentUser, session);

        List<ChatMessageResponse> messages =
                chatMessageRepository
                        .findBySession_IdOrderBySentAtAsc(sessionId)
                        .stream()
                        .map(this::mapResponse)
                        .toList();

        return new ChatHistoryResponse(
                sessionId,
                messages
        );
    }

    // ==========================================
    // VALIDATE SESSION PARTICIPANT
    // ==========================================

    private void validateParticipant(
            User user,
            MentorshipSession session
    ) {

        boolean isMentor =
                session.getMentor()
                        .getId()
                        .equals(user.getId());

        boolean isStudent =
                session.getStudent() != null
                        && session.getStudent()
                        .getId()
                        .equals(user.getId());

        if (!isMentor && !isStudent) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not authorized to access this session chat"
            );
        }
    }

    // ==========================================
    // VALIDATE CHAT SESSION STATUS
    // ==========================================

    private void validateChatStatus(
            MentorshipSession session
    ) {

        if (session.getStatus() != SessionStatus.CONFIRMED
                && session.getStatus() != SessionStatus.IN_PROGRESS) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Chat is available only for confirmed or ongoing sessions"
            );
        }
    }

    // ==========================================
    // FIND USER
    // ==========================================

    private User getUserByEmail(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found"
                        )
                );
    }

    // ==========================================
    // FIND SESSION
    // ==========================================

    private MentorshipSession getSession(UUID sessionId) {

        return sessionRepository.findById(sessionId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Session not found"
                        )
                );
    }

    // ==========================================
    // MAP ENTITY TO RESPONSE
    // ==========================================

    private ChatMessageResponse mapResponse(
            ChatMessage message
    ) {

        return new ChatMessageResponse(
                message.getId(),
                message.getSession().getId(),
                message.getSender().getId(),
                message.getSender().getFullName(),
                message.getContent(),
                message.getSentAt()
        );
    }
}
