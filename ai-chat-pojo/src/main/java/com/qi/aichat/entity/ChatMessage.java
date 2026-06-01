package com.qi.aichat.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ChatMessage {
    private Long id;
    private Long userId;
    private Long sessionId;
    private String role;
    private String content;
    private LocalDateTime createTime;
}
