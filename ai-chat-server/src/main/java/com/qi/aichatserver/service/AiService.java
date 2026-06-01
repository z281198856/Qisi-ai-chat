package com.qi.aichatserver.service;

import com.qi.aichat.entity.ChatMessage;

import java.util.List;

public interface AiService {

    String chat(Long userId, String message, Long sessionId);

    List<ChatMessage> history(Long userId,Long sessionId);
}