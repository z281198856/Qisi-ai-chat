package com.qi.aichatserver.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.qi.aichat.entity.ChatMessage;
import com.qi.aichatserver.mapper.ChatMessageMapper;
import com.qi.aichatserver.mapper.ChatSessionMapper;
import com.qi.aichatserver.service.AiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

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

    private String parseDeepSeekContent(String chunk) {

        try {
            String[] lines = chunk.split("\n");
            StringBuilder contentBuilder = new StringBuilder();

            for (String line : lines) {
                String json = line.trim();

                if (json.length() == 0) {
                    continue;
                }

                if (json.startsWith("data:")) {
                    json = json.substring(5).trim();
                }

                if ("[DONE]".equals(json)) {
                    return null;
                }

                if (!json.startsWith("{")) {
                    continue;
                }

                ObjectMapper objectMapper = new ObjectMapper();

                JsonNode root = objectMapper.readTree(json);

                JsonNode contentNode = root
                        .path("choices")
                        .get(0)
                        .path("delta")
                        .path("content");

                if (!contentNode.isMissingNode()) {
                    contentBuilder.append(contentNode.asText());
                }
            }

            if (contentBuilder.length() > 0) {
                return contentBuilder.toString();
            }

        } catch (Exception e) {
            return null;
        }

        return null;
    }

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

    @Override
    public SseEmitter streamChat(Long userId, Long sessionId, String message) {
        SseEmitter emitter = new SseEmitter(0L);

        new Thread(()->{
            try{
                List<ChatMessage> history = chatMessageMapper.historyForContext(userId, sessionId);
                Collections.reverse(history);
                List<Map<String,Object>> messages = new ArrayList<>();
                for (ChatMessage item : history) {
                    Map<String, Object> msg = new HashMap<>();
                    msg.put("role",item.getRole());
                    msg.put("content",item.getContent());
                    messages.add(msg);
                }

                Map<String, Object> userMessage = new HashMap<>();
                userMessage.put("role","user");
                userMessage.put("content",message);
                messages.add(userMessage);

                Map<String,Object> body = new HashMap<>();
                body.put("model",model);
                body.put("messages",messages);
                body.put("stream",true);

                StringBuilder fullAnswer = new StringBuilder();
                webClient.post()
                        .uri(baseUrl)
                        .header(
                                "Authorization",
                                "Bearer " + apiKey
                        )
                        .header(
                                "Content-Type",
                                "application/json"
                        )
                        .header(
                                "Accept",
                                "text/event-stream"
                        )
                        .bodyValue(body)
                        .retrieve()
                        .bodyToFlux(String.class)
                        .doOnNext(chunk-> {
                            try {
                                String content = parseDeepSeekContent(chunk);

                                if (content != null && !content.isEmpty()) {
                                    emitter.send(content);
                                    fullAnswer.append(content);
                                }
                            }catch (Exception e) {
                                throw new RuntimeException(e);
                            }
                        })
                        .doOnComplete(() -> {

                            try {

                                // 7. 保存用户消息
                                ChatMessage userMsg =
                                        new ChatMessage();

                                userMsg.setUserId(userId);
                                userMsg.setSessionId(sessionId);
                                userMsg.setRole("user");
                                userMsg.setContent(message);

                                chatMessageMapper.insert(userMsg);

                                // 8. 保存AI完整回复
                                ChatMessage aiMsg =
                                        new ChatMessage();

                                aiMsg.setUserId(userId);
                                aiMsg.setSessionId(sessionId);
                                aiMsg.setRole("assistant");
                                aiMsg.setContent(fullAnswer.toString());

                                chatMessageMapper.insert(aiMsg);

                                chatSessionMapper.updateTime(sessionId);

                                // 9. 结束SSE连接
                                emitter.complete();

                            } catch (Exception e) {

                                emitter.completeWithError(e);

                            }

                        })
                        .subscribe();

            } catch (Exception e) {
                emitter.completeWithError(e);
            }
        }).start();

        return emitter;
    }
}
