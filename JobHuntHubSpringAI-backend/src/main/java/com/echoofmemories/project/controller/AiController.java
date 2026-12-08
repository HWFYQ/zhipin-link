package com.echoofmemories.project.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.publisher.Flux;
import com.echoofmemories.project.service.RedisService;
import org.springframework.util.DigestUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

@Slf4j
@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class AiController {

    private final ChatClient chatClient;
    private final RedisService redisService;
    
    // AI缓存相关常量
    private static final String AI_ANSWER_CACHE_KEY = "ai:answer:";
    private static final long AI_ANSWER_CACHE_TTL = 2; // 2小时
    
    private static final String SYSTEM_PROMPT = """
            你是一个专业、友好的AI助手。
            你的任务是帮助用户解答问题，提供建议和信息。
            请用简洁、准确的语言回答问题。
            如果不确定答案，请诚实地说明。
            """;
            
    private static final String RECRUITER_ASSISTANT_PROMPT = """
            你是JobHuntHub招聘平台的专业AI招聘助手，专门为招聘者提供服务。
            你的职责包括：
            1. 协助招聘者撰写和优化职位描述
            2. 提供面试问题建议和候选人评估指导
            3. 解答招聘流程相关问题
            4. 提供行业薪资和人才市场分析
            5. 协助处理投递简历的筛选建议
            
            请始终保持专业、友好的语调，提供实用的招聘建议。
            回答要简洁明了，重点突出，便于招聘者快速理解和应用。
            """;

    @GetMapping(value = "/chat-stream")
    public SseEmitter chatStream(@RequestParam String message, @RequestParam String chatId) {
        SseEmitter sseEmitter = new SseEmitter(180000L);
        
        try {
            Flux<String> contentFlux = chatClient.prompt()
                    .system(SYSTEM_PROMPT)
                    .user(message)
                    .stream()
                    .content();
            
            contentFlux.subscribe(
                    chunk -> {
                        try {
                            sseEmitter.send(SseEmitter.event().data(chunk));
                        } catch (IOException e) {
                            log.warn("SSE连接已关闭: {}", e.getMessage());
                            sseEmitter.completeWithError(e);
                        }
                    },
                    error -> {
                        log.error("AI流式咨询失败", error);
                        sseEmitter.completeWithError(error);
                    },
                    () -> {
                        try {
                            sseEmitter.send(SseEmitter.event().data("[DONE]"));
                            sseEmitter.complete();
                        } catch (IOException e) {
                            sseEmitter.completeWithError(e);
                        }
                    }
            );
        } catch (Exception e) {
            log.error("创建流式对话失败", e);
            sseEmitter.completeWithError(e);
        }
        
        return sseEmitter;
    }
    
    @GetMapping(value = "/recruiter-assistant-stream")
    public SseEmitter recruiterAssistantStream(@RequestParam String message, @RequestParam String chatId) {
        SseEmitter sseEmitter = new SseEmitter(180000L);
        
        // 生成缓存key（基于消息内容的hash）
        String messageHash = DigestUtils.md5DigestAsHex(message.getBytes(StandardCharsets.UTF_8));
        String cacheKey = AI_ANSWER_CACHE_KEY + messageHash;
        
        // 先检查缓存
        String cachedAnswer = redisService.get(cacheKey, String.class);
        if (cachedAnswer != null) {
            try {
                // 模拟流式输出缓存的答案
                String[] words = cachedAnswer.split(" ");
                for (String word : words) {
                    sseEmitter.send(SseEmitter.event().data(word + " "));
                    Thread.sleep(50); // 模拟打字机效果
                }
                sseEmitter.send(SseEmitter.event().data("[DONE]"));
                sseEmitter.complete();
                return sseEmitter;
            } catch (Exception e) {
                // 缓存输出失败，继续正常流程
            }
        }
        
        try {
            Flux<String> contentFlux = chatClient.prompt()
                    .system(RECRUITER_ASSISTANT_PROMPT)
                    .user(message)
                    .stream()
                    .content();
            
            StringBuilder fullAnswer = new StringBuilder();
            
            contentFlux.subscribe(
                    chunk -> {
                        try {
                            sseEmitter.send(SseEmitter.event().data(chunk));
                            fullAnswer.append(chunk);
                        } catch (IOException e) {
                            sseEmitter.completeWithError(e);
                        }
                    },
                    error -> {
                        sseEmitter.completeWithError(error);
                    },
                    () -> {
                        try {
                            sseEmitter.send(SseEmitter.event().data("[DONE]"));
                            sseEmitter.complete();
                            
                            // 缓存完整答案
                            if (fullAnswer.length() > 0) {
                                redisService.set(cacheKey, fullAnswer.toString(), AI_ANSWER_CACHE_TTL, TimeUnit.HOURS);
                            }
                        } catch (IOException e) {
                            sseEmitter.completeWithError(e);
                        }
                    }
            );
        } catch (Exception e) {
            sseEmitter.completeWithError(e);
        }
        
        return sseEmitter;
    }
}
