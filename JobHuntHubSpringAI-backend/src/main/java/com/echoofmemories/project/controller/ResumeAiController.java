package com.echoofmemories.project.controller;

import com.echoofmemories.project.common.Result;
import com.echoofmemories.project.dto.AiGenerationResponse;
import com.echoofmemories.project.dto.JobMatchRequest;
import com.echoofmemories.project.dto.ResumeOptimizationRequest;
import com.echoofmemories.project.security.SecurityUtils;
import com.echoofmemories.project.service.ResumeAiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Tag(name = "简历AI优化", description = "简历AI优化相关接口")
@RestController
@RequestMapping("/resume/ai")
@RequiredArgsConstructor
public class ResumeAiController {

    private final ResumeAiService resumeAiService;

    @Operation(summary = "简历优化建议")
    @PostMapping("/optimize")
    public Result<AiGenerationResponse> optimizeResume(@Valid @RequestBody ResumeOptimizationRequest request) {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            AiGenerationResponse response = resumeAiService.optimizeResume(request.getResumeId(), userId);
            return Result.success(response);
        } catch (Exception e) {
            return Result.error("获取简历优化建议失败: " + e.getMessage());
        }
    }

    @Operation(summary = "生成自我评价")
    @PostMapping("/self-evaluation")
    public Result<AiGenerationResponse> generateSelfEvaluation(@Valid @RequestBody ResumeOptimizationRequest request) {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            AiGenerationResponse response = resumeAiService.generateSelfEvaluation(request.getResumeId(), userId);
            return Result.success(response);
        } catch (Exception e) {
            return Result.error("生成自我评价失败: " + e.getMessage());
        }
    }

    @Operation(summary = "职位匹配度分析")
    @PostMapping("/job-match")
    public Result<AiGenerationResponse> analyzeJobMatch(@Valid @RequestBody JobMatchRequest request) {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            AiGenerationResponse response = resumeAiService.analyzeJobMatch(request.getResumeId(), request.getJobId(),
                    userId);
            return Result.success(response);
        } catch (Exception e) {
            return Result.error("职位匹配度分析失败: " + e.getMessage());
        }
    }
}
