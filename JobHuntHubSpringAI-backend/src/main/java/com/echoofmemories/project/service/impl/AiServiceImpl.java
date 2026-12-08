package com.echoofmemories.project.service.impl;

import com.echoofmemories.project.dto.AiRequest;
import com.echoofmemories.project.dto.AiResponse;
import com.echoofmemories.project.service.AiService;
import com.echoofmemories.project.service.RedisService;
import com.echoofmemories.project.service.SpringAiService;
import com.echoofmemories.project.exception.CustomException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * AI服务实现类 - 基于Spring AI
 * 
 * @author EchoOfMemories
 * @since 2025-01-27
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiServiceImpl implements AiService {

    private final SpringAiService springAiService;
    private final RedisService redisService;

    private final ConcurrentHashMap<Long, UserRateLimit> userRateLimits = new ConcurrentHashMap<>();
    private static final int RATE_LIMIT = 30;
    
    // Redis缓存相关常量
    private static final String AI_RESPONSE_CACHE_KEY = "ai:response:";
    private static final long AI_RESPONSE_CACHE_TTL = 60; // 60分钟

    private static class UserRateLimit {
        private final AtomicInteger requestCount = new AtomicInteger(0);
        private final AtomicLong lastResetTime = new AtomicLong(System.currentTimeMillis());

        public boolean canRequest(int limit) {
            long now = System.currentTimeMillis();
            long lastReset = lastResetTime.get();

            if (now - lastReset > 60000) {
                if (lastResetTime.compareAndSet(lastReset, now)) {
                    requestCount.set(0);
                }
            }

            return requestCount.incrementAndGet() <= limit;
        }
    }

    @Override
    public AiResponse generateContent(AiRequest request) {
        log.info("开始AI内容生成，用户ID：{}，类型：{}", request.getUserId(), request.getType());

        if (!isAvailable()) {
            throw new CustomException("AI服务当前不可用");
        }

        if (!checkRateLimit(request.getUserId())) {
            throw new CustomException("请求过于频繁，请稍后重试");
        }
        
        // 生成缓存key
        String cacheKey = generateCacheKey(request);
        
        // 尝试从缓存获取
        AiResponse cachedResponse = redisService.get(cacheKey, AiResponse.class);
        if (cachedResponse != null) {
            log.info("AI响应缓存命中，用户ID：{}，类型：{}", request.getUserId(), request.getType());
            return cachedResponse;
        }

        String systemPrompt = buildSystemPrompt(request.getType());
        String userPrompt = buildUserPrompt(request);

        AiResponse response = callSpringAi(systemPrompt, userPrompt, request);
        
        // 写入缓存
        if (response != null && StringUtils.hasText(response.getContent())) {
            redisService.set(cacheKey, response, AI_RESPONSE_CACHE_TTL, TimeUnit.MINUTES);
            log.info("AI响应已缓存，用户ID：{}，类型：{}", request.getUserId(), request.getType());
        }
        
        return response;
    }

    @Override
    public AiResponse generateSummary(String content, Long userId) {
        if (!StringUtils.hasText(content)) {
            throw new CustomException("内容不能为空");
        }

        AiRequest request = new AiRequest();
        request.setPrompt("请为以下内容生成一个简洁的摘要");
        request.setContext(content);
        request.setType(AiRequest.AiGenerateType.POST_SUMMARY);
        request.setUserId(userId);

        return generateContent(request);
    }

    @Override
    public AiResponse generateTags(String content, Long userId) {
        if (!StringUtils.hasText(content)) {
            throw new CustomException("内容不能为空");
        }

        AiRequest request = new AiRequest();
        request.setPrompt("请为以下内容生成3-5个相关标签");
        request.setContext(content);
        request.setType(AiRequest.AiGenerateType.POST_TAGS);
        request.setUserId(userId);

        return generateContent(request);
    }

    @Override
    public boolean testConnection() {
        try {
            AiRequest testRequest = new AiRequest();
            testRequest.setPrompt("Hello");
            testRequest.setType(AiRequest.AiGenerateType.GENERAL_CONTENT);
            testRequest.setMaxTokens(10);
            testRequest.setUserId(0L); // 测试请求使用特殊用户ID

            AiResponse response = generateContent(testRequest);
            return response != null && StringUtils.hasText(response.getContent());
        } catch (Exception e) {
            log.warn("AI服务连接测试失败：{}", e.getMessage());
            return false;
        }
    }

    @Override
    public boolean isAvailable() {
        return springAiService.isAvailable();
    }

    @Override
    public String getServiceStatus() {
        if (springAiService.isAvailable()) {
            return "Spring AI服务正常运行";
        }
        return "Spring AI服务不可用";
    }

    private boolean checkRateLimit(Long userId) {
        if (userId == null || userId == 0L) {
            return true;
        }

        UserRateLimit userLimit = userRateLimits.computeIfAbsent(userId, k -> new UserRateLimit());
        return userLimit.canRequest(RATE_LIMIT);
    }

    /**
     * 构建系统提示词
     */
    private String buildSystemPrompt(AiRequest.AiGenerateType type) {
        switch (type) {
            case POST_CONTENT:
                return "你是一个专业的内容创作助手。请根据用户的要求，创作高质量、有价值的文章内容。" +
                        "内容应该结构清晰、逻辑性强，适合在论坛或博客上发布。使用中文回答。";

            case POST_SUMMARY:
                return "你是一个专业的内容摘要助手。请为用户提供的内容生成简洁、准确的摘要。" +
                        "摘要应该抓住内容的核心要点，长度控制在200字以内。使用中文回答。";

            case POST_TAGS:
                return "你是一个专业的标签生成助手。请为用户提供的内容生成3-5个相关标签。" +
                        "标签应该准确反映内容主题，有助于内容分类和检索。请只返回标签，用逗号分隔。使用中文回答。";

            case GENERAL_CONTENT:
            default:
                return "你是一个有帮助的助手。请根据用户的要求提供准确、有用的回答。使用中文回答。";
        }
    }

    /**
     * 构建用户提示词
     */
    private String buildUserPrompt(AiRequest request) {
        StringBuilder promptBuilder = new StringBuilder();

        // 添加用户的提示词
        if (StringUtils.hasText(request.getPrompt())) {
            promptBuilder.append(request.getPrompt());
        }

        // 如果有上下文内容，添加到提示词中
        if (StringUtils.hasText(request.getContext())) {
            promptBuilder.append("\n\n参考内容：\n").append(request.getContext());
        }

        return promptBuilder.toString();
    }

    /**
     * 调用Spring AI
     */
    private AiResponse callSpringAi(String systemPrompt, String userPrompt, AiRequest request) {
        long startTime = System.currentTimeMillis();

        try {
            String fullPrompt = systemPrompt + "\n\n" + userPrompt;
            String chatId = "user_" + (request.getUserId() != null ? request.getUserId() : "anonymous");

            log.info("调用Spring AI，用户：{}", request.getUserId());

            String content = springAiService.chatWithMemory(fullPrompt, chatId);

            if (!StringUtils.hasText(content)) {
                throw new CustomException("AI生成内容为空");
            }

            if (containsInappropriateContent(content)) {
                throw new CustomException("生成内容包含不适当信息，请修改提示词后重试");
            }

            long duration = System.currentTimeMillis() - startTime;

            log.info("Spring AI生成完成，用户：{}，耗时：{}ms", request.getUserId(), duration);

            return AiResponse.success(content.trim(), "spring-ai", request.getType(), duration, null);

        } catch (CustomException e) {
            throw e;
        } catch (Exception e) {
            log.error("Spring AI调用失败，用户：{}，错误：{}", request.getUserId(), e.getMessage(), e);
            throw new CustomException("AI服务暂时不可用，请稍后重试");
        }
    }
    
    /**
     * 生成缓存key
     */
    private String generateCacheKey(AiRequest request) {
        StringBuilder keyBuilder = new StringBuilder(AI_RESPONSE_CACHE_KEY);
        keyBuilder.append(request.getType().name()).append(":");
        
        // 添加提示词的哈希值作为key的一部分
        String promptHash = String.valueOf(request.getPrompt().hashCode());
        keyBuilder.append(promptHash).append(":");
        
        // 如果有上下文，添加上下文的哈希值
        if (StringUtils.hasText(request.getContext())) {
            String contextHash = String.valueOf(request.getContext().hashCode());
            keyBuilder.append(contextHash);
        }
        
        return keyBuilder.toString();
    }

    private boolean containsInappropriateContent(String content) {
        if (!StringUtils.hasText(content)) {
            return false;
        }

        String[] inappropriateWords = {
                "违法", "犯罪", "暴力", "色情", "赌博",
                "政治敏感", "恶意攻击", "人身攻击"
        };

        String lowerContent = content.toLowerCase();
        for (String word : inappropriateWords) {
            if (lowerContent.contains(word.toLowerCase())) {
                log.warn("检测到不适当内容：{}", word);
                return true;
            }
        }

        return false;
    }
}
