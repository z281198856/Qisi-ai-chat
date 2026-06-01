package com.qi.aichatserver.mapper;


import com.qi.aichat.entity.ChatSession;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ChatSessionMapper {
    void insert(ChatSession chatSession);

    List<ChatSession> list(Long userId);

    void updateTitle(Long sessionId, String title);
}
