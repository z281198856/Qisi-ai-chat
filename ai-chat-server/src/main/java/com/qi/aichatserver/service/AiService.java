package com.qi.aichatserver.service;

import com.qi.aichat.entity.ChatMessage;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

public interface AiService {

    String chat(Long userId, String message, Long sessionId);

    List<ChatMessage> history(Long userId,Long sessionId);

    SseEmitter streamChat(Long userId, Long sessionId, String message);
}