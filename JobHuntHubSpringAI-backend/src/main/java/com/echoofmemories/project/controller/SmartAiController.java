package com.echoofmemories.project.controller;

import com.echoofmemories.project.common.Result;
import com.echoofmemories.project.dto.AiGenerationResponse;
import com.echoofmemories.project.security.SecurityUtils;
import com.echoofmemories.project.service.SmartAiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "智能AI功能", description = "智能AI功能相关接口")
@RestController
@RequestMapping("/smart-ai")
@RequiredArgsConstructor
public class SmartAiController {

    private final SmartAiService smartAiService;

    @Operation(summary = "AI职位推荐")
    @GetMapping("/recommend-jobs")
    public Result<AiGenerationResponse> recommendJobs(
            @RequestParam(defaultValue = "5") Integer limit) {
        Long userId = SecurityUtils.getCurrentUserId();
        AiGenerationResponse response = smartAiService.recommendJobs(userId, limit);
        return Result.success(response);
    }

    @Operation(summary = "AI候选人推荐")
    @GetMapping("/recommend-candidates/{jobId}")
    public Result<AiGenerationResponse> recommendCandidates(
            @PathVariable Long jobId,
            @RequestParam(defaultValue = "5") Integer limit) {
        Long userId = SecurityUtils.getCurrentUserId();
        AiGenerationResponse response = smartAiService.recommendCandidates(jobId, userId, limit);
        return Result.success(response);
    }

    @Operation(summary = "AI智能搜索")
    @GetMapping("/intelligent-search")
    public Result<AiGenerationResponse> intelligentSearch(
            @RequestParam String query) {
        Long userId = SecurityUtils.getCurrentUserId();
        AiGenerationResponse response = smartAiService.intelligentSearch(query, userId);
        return Result.success(response);
    }

    @Operation(summary = "AI职位匹配分析")
    @GetMapping("/analyze-match")
    public Result<AiGenerationResponse> analyzeJobMatch(
            @RequestParam Long resumeId,
            @RequestParam Long jobId) {
        Long userId = SecurityUtils.getCurrentUserId();
        AiGenerationResponse response = smartAiService.analyzeJobMatch(resumeId, jobId, userId);
        return Result.success(response);
    }

    @Operation(summary = "AI生成面试问题")
    @GetMapping("/interview-questions/{jobId}")
    public Result<AiGenerationResponse> generateInterviewQuestions(@PathVariable Long jobId) {
        AiGenerationResponse response = smartAiService.generateInterviewQuestions(jobId);
        return Result.success(response);
    }

    @Operation(summary = "AI优化职位描述")
    @PostMapping("/optimize-jd/{jobId}")
    public Result<AiGenerationResponse> optimizeJobDescription(
            @PathVariable Long jobId) {
        Long userId = SecurityUtils.getCurrentUserId();
        AiGenerationResponse response = smartAiService.optimizeJobDescription(jobId, userId);
        return Result.success(response);
    }

    @Operation(summary = "AI薪资分析")
    @GetMapping("/analyze-salary")
    public Result<AiGenerationResponse> analyzeSalaryRange(
            @RequestParam String jobTitle,
            @RequestParam String location) {
        AiGenerationResponse response = smartAiService.analyzeSalaryRange(jobTitle, location);
        return Result.success(response);
    }

    @Operation(summary = "AI竞争力分析")
    @GetMapping("/analyze-competitiveness/{resumeId}")
    public Result<AiGenerationResponse> analyzeCompetitiveness(
            @PathVariable Long resumeId) {
        Long userId = SecurityUtils.getCurrentUserId();
        AiGenerationResponse response = smartAiService.analyzeCompetitiveness(resumeId, userId);
        return Result.success(response);
    }
}
