package com.qi.aichatserver.mapper;

import com.qi.aichat.entity.ChatMessage;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ChatMessageMapper {
    void insert(ChatMessage chatMessage);

    List<ChatMessage> history(Long userId,Long sessionId);

    List<ChatMessage> historyForContext(Long userId,Long sessionId);
}
