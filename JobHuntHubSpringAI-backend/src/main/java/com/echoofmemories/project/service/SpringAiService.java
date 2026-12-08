package com.echoofmemories.project.service;

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.publisher.Flux;

/**
 * Spring AI 服务接口
 * 提供基于 Spring AI 框架的对话功能
 * 
 * @author EchoOfMemories
 * @since 2025-01-17
 */
public interface SpringAiService {

    /**
     * 同步对话（单次）
     * 
     * @param message 用户消息
     * @return AI 回复
     */
    String chat(String message);

    /**
     * 多轮对话（带记忆）
     * 
     * @param message 用户消息
     * @param chatId  会话ID
     * @return AI 回复
     */
    String chatWithMemory(String message, String chatId);

    /**
     * 流式对话（SSE） - 返回 Flux
     * 
     * @param message 用户消息
     * @param chatId  会话ID
     * @return 流式响应
     */
    Flux<String> chatStream(String message, String chatId);

    /**
     * 流式对话（SSE） - 返回 SseEmitter（推荐）
     * 
     * @param message 用户消息
     * @param chatId  会话ID
     * @return SSE Emitter
     */
    SseEmitter chatStreamSse(String message, String chatId);

    /**
     * 检查 Spring AI 服务是否可用
     * 
     * @return true-可用，false-不可用
     */
    boolean isAvailable();
}
