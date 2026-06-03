package com.qi.aichatserver.service;


import com.qi.aichat.entity.ChatSession;

import java.util.List;

public interface SessionService {

    ChatSession create(Long userId);


    List<ChatSession> list(Long userId);

    void delete(Long userId, Long sessionId);
}
