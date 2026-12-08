package com.echoofmemories.project.service.impl;

import com.echoofmemories.project.service.SpringAiService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.publisher.Flux;

import java.io.IOException;

/**
 * Spring AI 服务实现类
 * 
 * @author EchoOfMemories
 * @since 2025-01-17
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SpringAiServiceImpl implements SpringAiService {

    private final ChatClient chatClient;
    private final ChatMemory chatMemory;


    @Override
    public String chat(String message) {
        log.info("Spring AI 同步对话，消息：{}", message);

        try {
            ChatResponse response = chatClient
                    .prompt()
                    .user(message)
                    .call()
                    .chatResponse();

            String content = response.getResult().getOutput().getText();
            log.info("Spring AI 回复：{}", content);
            return content;

        } catch (Exception e) {
            log.error("Spring AI 对话失败", e);
            return "抱歉，AI 服务暂时不可用：" + e.getMessage();
        }
    }

    @Override
    public String chatWithMemory(String message, String chatId) {
        log.info("Spring AI 多轮对话，会话ID：{}，消息：{}", chatId, message);

        try {
            ChatResponse response = chatClient
                    .prompt()
                    .user(message)
                    .advisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                    .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                    .call()
                    .chatResponse();

            String content = response.getResult().getOutput().getText();
            log.info("Spring AI 回复：{}", content);
            return content;

        } catch (Exception e) {
            log.error("Spring AI 多轮对话失败", e);
            return "抱歉，AI 服务暂时不可用：" + e.getMessage();
        }
    }

    @Override
    public Flux<String> chatStream(String message, String chatId) {
        log.info("Spring AI 流式对话，会话ID：{}，消息：{}", chatId, message);

        try {
            return chatClient
                    .prompt()
                    .user(message)
                    .advisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                    .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                    .stream()
                    .content();

        } catch (Exception e) {
            log.error("Spring AI 流式对话失败", e);
            return Flux.just("抱歉，AI 服务暂时不可用：" + e.getMessage());
        }
    }

    @Override
    public SseEmitter chatStreamSse(String message, String chatId) {
        log.info("Spring AI 流式对话（SSE），会话ID：{}，消息：{}", chatId, message);
        SseEmitter sseEmitter = new SseEmitter(180000L);
        
        try {
            Flux<String> contentFlux = chatClient
                    .prompt()
                    .user(message)
                    .advisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                    .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                    .stream()
                    .content();
            
            var disposable = contentFlux.subscribe(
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
                            log.error("发送完成标记失败", e);
                            sseEmitter.completeWithError(e);
                        }
                    }
            );
            
            sseEmitter.onCompletion(() -> {
                log.info("SSE连接完成，取消订阅");
                disposable.dispose();
            });
            
            sseEmitter.onTimeout(() -> {
                log.warn("SSE连接超时，取消订阅");
                disposable.dispose();
                sseEmitter.complete();
            });
            
            sseEmitter.onError(error -> {
                log.error("SSE连接发生错误", error);
                disposable.dispose();
                sseEmitter.completeWithError(error);
            });
        } catch (Exception e) {
            log.error("创建流式对话失败", e);
            sseEmitter.completeWithError(e);
        }
        
        return sseEmitter;
    }


    @Override
    public boolean isAvailable() {
        try {
            // 检查 ChatClient 是否已注入
            if (chatClient == null) {
                log.error("ChatClient 未注入，Spring AI 服务不可用");
                return false;
            }

            // 简单测试是否能调用
            log.info("测试 Spring AI 服务可用性...");
            String testResponse = chat("hi");
            boolean available = testResponse != null && !testResponse.contains("暂时不可用");

            if (available) {
                log.info("Spring AI 服务可用");
            } else {
                log.warn("Spring AI 服务测试失败，返回：{}", testResponse);
            }

            return available;
        } catch (Exception e) {
            log.error("Spring AI 服务不可用", e);
            return false;
        }
    }
}
