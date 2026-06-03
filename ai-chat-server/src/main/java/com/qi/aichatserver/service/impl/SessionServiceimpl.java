package com.qi.aichatserver.service.impl;

import com.qi.aichat.entity.ChatSession;
import com.qi.aichatserver.mapper.ChatMessageMapper;
import com.qi.aichatserver.mapper.ChatSessionMapper;
import com.qi.aichatserver.service.SessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SessionServiceimpl implements SessionService {

    @Autowired
    public ChatSessionMapper chatSessionMapper;
    @Autowired
    public ChatMessageMapper chatMessageMapper;


    @Override
    public ChatSession create(Long userId) {
        ChatSession chatSession = new ChatSession();
        chatSession.setTitle("新对话");
        chatSession.setUserId(userId);
        chatSession.setCreateTime(LocalDateTime.now());
        chatSession.setUpdateTime(LocalDateTime.now());
        chatSessionMapper.insert(chatSession);
        return chatSession;
    }

    @Override
    public List<ChatSession> list(Long userId) {
        return chatSessionMapper.list(userId);
    }

    @Override
    public void delete(Long userId, Long sessionId) {
        ChatSession session= chatSessionMapper.getById(sessionId);
        if (session==null) {
            throw new RuntimeException("会话不存在");
        }
        if (!session.getUserId().equals(userId)) {
            throw new RuntimeException("无权限");
        }
        chatMessageMapper.deleteBySessionId(sessionId);
        chatSessionMapper.deleteById(sessionId);

    }
}
