package com.qi.aichatserver.mapper;


import com.qi.aichat.entity.ChatSession;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ChatSessionMapper {
    void insert(ChatSession chatSession);

    List<ChatSession> list(@Param("userId") Long userId);

    void updateTitle(@Param("sessionId") Long sessionId, @Param("title") String title);


    ChatSession getById(@Param("id") Long id);


    void deleteById(@Param("sessionId") Long sessionId);

    void updateTime(@Param("sessionId") Long sessionId);
}
