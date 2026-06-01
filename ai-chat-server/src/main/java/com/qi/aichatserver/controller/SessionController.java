package com.qi.aichatserver.controller;


import com.qi.aichat.entity.ChatSession;
import com.qi.aichatcommon.result.Result;
import com.qi.aichatserver.service.SessionService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/session")
public class SessionController {
    @Autowired
    public SessionService sessionService;

    @PostMapping("/create")
    public Result<ChatSession> create(HttpServletRequest request) {
        Long userId = Long.valueOf(request.getAttribute("userId").toString());
        ChatSession chatSession = sessionService.create(userId);
        return Result.success(chatSession);
    }

    @GetMapping("/list")
    public Result<List<ChatSession>> list(HttpServletRequest request) {
        Long userId = Long.valueOf(request.getAttribute("userId").toString());
        List<ChatSession> list= sessionService.list(userId);
        return Result.success(list);
    }
}
