package com.qi.aichatserver.mapper;

import com.qi.aichat.entity.ChatMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ChatMessageMapper {
    void insert(ChatMessage chatMessage);

    List<ChatMessage> history(@Param("userId") Long userId,@Param("sessionId") Long sessionId);

    List<ChatMessage> historyForContext(@Param("userId") Long userId,@Param("sessionId") Long sessionId);

    void deleteBySessionId(@Param("sessionId") Long sessionId);
}
