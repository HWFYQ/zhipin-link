package com.echoofmemories.project.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.echoofmemories.project.common.Result;
import com.echoofmemories.project.dto.ApplicationRequest;
import com.echoofmemories.project.dto.UpdateApplicationStatusRequest;
import com.echoofmemories.project.entity.Application;
import com.echoofmemories.project.security.SecurityUtils;
import com.echoofmemories.project.service.ApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Tag(name = "投递管理", description = "投递相关接口")
@RestController
@RequestMapping("/application")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;

    @Operation(summary = "投递职位")
    @PostMapping
    public Result<String> applyJob(@Valid @RequestBody ApplicationRequest request) {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            boolean success = applicationService.applyJob(request.getJobId(), request.getResumeId(), userId);
            return success ? Result.success("投递成功") : Result.error("投递失败");
        } catch (Exception e) {
            return Result.error("投递失败: " + e.getMessage());
        }
    }

    @Operation(summary = "撤回投递")
    @DeleteMapping("/{id}")
    public Result<String> withdrawApplication(@PathVariable Long id) {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            boolean success = applicationService.withdrawApplication(id, userId);
            return success ? Result.success("撤回成功") : Result.error("撤回失败");
        } catch (Exception e) {
            return Result.error("撤回失败: " + e.getMessage());
        }
    }

    @Operation(summary = "查询个人投递记录")
    @GetMapping("/my")
    public Result<IPage<Application>> getMyApplications(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long jobId) {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            IPage<Application> applications = applicationService.getMyApplications(page, pageSize, userId, status, jobId);
            return Result.success(applications);
        } catch (Exception e) {
            return Result.error("查询投递记录失败: " + e.getMessage());
        }
    }

    @Operation(summary = "查询收到的投递列表")
    @GetMapping("/received")
    public Result<IPage<Application>> getReceivedApplications(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            IPage<Application> applications = applicationService.getReceivedApplications(page, pageSize, userId,
                    status);
            return Result.success(applications);
        } catch (Exception e) {
            return Result.error("查询收到的投递失败: " + e.getMessage());
        }
    }

    @Operation(summary = "管理员查看所有投递记录")
    @GetMapping("/all")
    public Result<IPage<Application>> getAllApplications(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        try {
            IPage<Application> applications = applicationService.getAllApplications(page, pageSize, status);
            return Result.success(applications);
        } catch (Exception e) {
            return Result.error("查询所有投递失败: " + e.getMessage());
        }
    }

    @Operation(summary = "查询投递详情")
    @GetMapping("/{id}")
    public Result<Application> getApplicationById(@PathVariable Long id) {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            Application application = applicationService.getApplicationWithDetails(id, userId);
            return Result.success(application);
        } catch (Exception e) {
            return Result.error("查询投递详情失败: " + e.getMessage());
        }
    }

    @Operation(summary = "更新投递状态")
    @PutMapping("/status")
    public Result<String> updateApplicationStatus(@Valid @RequestBody UpdateApplicationStatusRequest request) {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            boolean success = applicationService.updateApplicationStatus(request.getApplicationId(),
                    request.getStatus(), userId);
            return success ? Result.success("更新投递状态成功") : Result.error("更新投递状态失败");
        } catch (Exception e) {
            return Result.error("更新投递状态失败: " + e.getMessage());
        }
    }
}
