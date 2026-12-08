package com.echoofmemories.project.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.echoofmemories.project.common.Result;
import com.echoofmemories.project.dto.CancelInterviewRequest;
import com.echoofmemories.project.dto.InterviewRequest;
import com.echoofmemories.project.dto.UpdateInterviewStatusRequest;
import com.echoofmemories.project.entity.Interview;
import com.echoofmemories.project.security.SecurityUtils;
import com.echoofmemories.project.service.InterviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Tag(name = "面试管理", description = "面试相关接口")
@RestController
@RequestMapping("/interview")
@RequiredArgsConstructor
public class InterviewController {

    private final InterviewService interviewService;

    @Operation(summary = "创建面试邀请")
    @PostMapping
    public Result<String> createInterview(@Valid @RequestBody InterviewRequest request) {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            Interview interview = new Interview();
            BeanUtils.copyProperties(request, interview);
            boolean success = interviewService.createInterview(interview, userId);
            return success ? Result.success("创建面试邀请成功") : Result.error("创建面试邀请失败");
        } catch (Exception e) {
            return Result.error("创建面试邀请失败: " + e.getMessage());
        }
    }

    @Operation(summary = "更新面试信息")
    @PutMapping
    public Result<String> updateInterview(@Valid @RequestBody InterviewRequest request) {
        try {
            if (request.getId() == null) {
                return Result.error("面试ID不能为空");
            }
            Long userId = SecurityUtils.getCurrentUserId();
            Interview interview = new Interview();
            BeanUtils.copyProperties(request, interview);
            boolean success = interviewService.updateInterview(interview, userId);
            return success ? Result.success("更新面试信息成功") : Result.error("更新面试信息失败");
        } catch (Exception e) {
            return Result.error("更新面试信息失败: " + e.getMessage());
        }
    }

    @Operation(summary = "确认面试")
    @PutMapping("/confirm/{id}")
    public Result<String> confirmInterview(@PathVariable Long id) {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            boolean success = interviewService.confirmInterview(id, userId);
            return success ? Result.success("确认面试成功") : Result.error("确认面试失败");
        } catch (Exception e) {
            return Result.error("确认面试失败: " + e.getMessage());
        }
    }

    @Operation(summary = "取消面试")
    @PutMapping("/cancel")
    public Result<String> cancelInterview(@Valid @RequestBody CancelInterviewRequest request) {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            boolean success = interviewService.cancelInterview(request.getInterviewId(), request.getCancelReason(),
                    userId);
            return success ? Result.success("取消面试成功") : Result.error("取消面试失败");
        } catch (Exception e) {
            return Result.error("取消面试失败: " + e.getMessage());
        }
    }

    @Operation(summary = "查询求职者面试列表")
    @GetMapping("/jobseeker")
    public Result<IPage<Interview>> getJobseekerInterviews(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            IPage<Interview> interviews = interviewService.getInterviewsByJobseeker(page, pageSize, userId, status);
            return Result.success(interviews);
        } catch (Exception e) {
            return Result.error("查询面试列表失败: " + e.getMessage());
        }
    }

    @Operation(summary = "查询招聘者面试列表")
    @GetMapping("/recruiter")
    public Result<IPage<Interview>> getRecruiterInterviews(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            IPage<Interview> interviews = interviewService.getInterviewsByRecruiter(page, pageSize, userId, status, keyword);
            return Result.success(interviews);
        } catch (Exception e) {
            return Result.error("查询面试列表失败: " + e.getMessage());
        }
    }

    @Operation(summary = "管理员查看所有面试记录")
    @GetMapping("/all")
    public Result<IPage<Interview>> getAllInterviews(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        try {
            IPage<Interview> interviews = interviewService.getAllInterviews(page, pageSize, status);
            return Result.success(interviews);
        } catch (Exception e) {
            return Result.error("查询所有面试失败: " + e.getMessage());
        }
    }

    @Operation(summary = "查询面试详情")
    @GetMapping("/{id}")
    public Result<Interview> getInterviewById(@PathVariable Long id) {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            Interview interview = interviewService.getInterviewWithDetails(id, userId);
            return Result.success(interview);
        } catch (Exception e) {
            return Result.error("查询面试详情失败: " + e.getMessage());
        }
    }

    @Operation(summary = "更新面试状态")
    @PutMapping("/status")
    public Result<String> updateInterviewStatus(@Valid @RequestBody UpdateInterviewStatusRequest request) {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            boolean success = interviewService.updateInterviewStatus(request.getInterviewId(), request.getStatus(),
                    userId);
            return success ? Result.success("更新面试状态成功") : Result.error("更新面试状态失败");
        } catch (Exception e) {
            return Result.error("更新面试状态失败: " + e.getMessage());
        }
    }
}
