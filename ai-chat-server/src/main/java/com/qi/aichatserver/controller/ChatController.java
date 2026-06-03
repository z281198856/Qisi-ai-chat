package com.qi.aichatserver.controller;

import com.qi.aichat.dto.ChatDTO;
import com.qi.aichat.entity.ChatMessage;
import com.qi.aichatcommon.result.Result;
import com.qi.aichatserver.service.AiService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @Autowired
    public AiService aiService;

    @PostMapping("/send")
    public Result send(@RequestBody ChatDTO chatDTO, HttpServletRequest request) {
        Long userId = Long.valueOf(request.getAttribute("userId").toString());
        String answer= aiService.chat(userId,chatDTO.getMessage(),chatDTO.getSessionId());
        return Result.success(answer);

    }

    @GetMapping("/history")
    public Result history(HttpServletRequest request,Long sessionId) {
        Long userId = Long.valueOf(request.getAttribute("userId").toString());
        List<ChatMessage> list = aiService.history(userId,sessionId);
        return Result.success(list);
    }

    @PostMapping("/stream")
    public SseEmitter stream(@RequestBody ChatDTO chatDTO,HttpServletRequest request) {
        Long userId = Long.valueOf(request.getAttribute("userId").toString());
        return aiService.streamChat(userId,chatDTO.getSessionId(),chatDTO.getMessage());
    }
}
