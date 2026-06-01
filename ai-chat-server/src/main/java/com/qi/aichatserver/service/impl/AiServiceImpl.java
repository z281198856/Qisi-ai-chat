package com.qi.aichatserver.service.impl;

import com.qi.aichat.entity.ChatMessage;
import com.qi.aichatserver.mapper.ChatMessageMapper;
import com.qi.aichatserver.mapper.ChatSessionMapper;
import com.qi.aichatserver.service.AiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.*;

@Service
public class AiServiceImpl implements AiService {

    @Value("${deepseek.api-key}")
    private String apiKey;

    @Value("${deepseek.base-url}")
    private String baseUrl;

    @Value("${deepseek.model}")
    private String model;
    @Autowired
    public ChatMessageMapper chatMessageMapper;
    @Autowired
    public ChatSessionMapper chatSessionMapper;

    private final WebClient webClient = WebClient.create();

    @Override
    public String chat(Long userId,String message,Long sessionId) {

        List<ChatMessage> history =
                chatMessageMapper.historyForContext(userId,sessionId);
        if(history.isEmpty()){

            String title;

            if(message.length() > 10){
                title = message.substring(0,10);
            }else{
                title = message;
            }

            chatSessionMapper.updateTitle(
                    sessionId,
                    title
            );
        }
        Collections.reverse(history);

        List<Map<String,Object>> messages =
                new ArrayList<>();

        for (ChatMessage item : history) {
            Map<String,Object> msg = new HashMap<>();
            msg.put("role", item.getRole());
            msg.put("content", item.getContent());
            messages.add(msg);
        }

        Map<String, Object> userMessage = new HashMap<>();
        userMessage.put("role", "user");
        userMessage.put("content", message);

        messages.add(userMessage);

        Map<String, Object> body = new HashMap<>();
        body.put("model", model);
        body.put("messages", messages);
        body.put("stream", false);

        Map result = webClient.post()
                .uri(baseUrl)
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .bodyValue(body)
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        List choices = (List) result.get("choices");
        Map firstChoice = (Map) choices.get(0);
        Map msg = (Map) firstChoice.get("message");

        String answer = (String) msg.get("content");

        ChatMessage userMsg = new ChatMessage();
        userMsg.setUserId(userId);
        userMsg.setRole("user");
        userMsg.setSessionId(sessionId);
        userMsg.setContent(message);
        chatMessageMapper.insert(userMsg);

        ChatMessage aiMsg =new ChatMessage();
        aiMsg.setUserId(userId);
        aiMsg.setRole("assistant");
        aiMsg.setSessionId(sessionId);
        aiMsg.setContent(answer);
        chatMessageMapper.insert(aiMsg);

        return answer;
    }

    @Override
    public List<ChatMessage> history(Long userId,Long sessionId) {
        List<ChatMessage> list= chatMessageMapper.history(userId,sessionId);
        return list;
    }
}
