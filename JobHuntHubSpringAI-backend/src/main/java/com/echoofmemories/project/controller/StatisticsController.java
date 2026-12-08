package com.echoofmemories.project.controller;

import com.echoofmemories.project.common.Result;
import com.echoofmemories.project.dto.*;
import com.echoofmemories.project.security.SecurityUtils;
import com.echoofmemories.project.service.StatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "统计分析", description = "统计分析相关接口")
@RestController
@RequestMapping("/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;

    @Operation(summary = "获取求职者统计数据")
    @GetMapping("/jobseeker")
    public Result<JobseekerStatistics> getJobseekerStatistics() {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            JobseekerStatistics statistics = statisticsService.getJobseekerStatistics(userId);
            return Result.success(statistics);
        } catch (Exception e) {
            return Result.error("获取求职者统计数据失败: " + e.getMessage());
        }
    }

    @Operation(summary = "获取招聘者统计数据")
    @GetMapping("/recruiter")
    public Result<RecruiterStatistics> getRecruiterStatistics() {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            RecruiterStatistics statistics = statisticsService.getRecruiterStatistics(userId);
            return Result.success(statistics);
        } catch (Exception e) {
            return Result.error("获取招聘者统计数据失败: " + e.getMessage());
        }
    }

    @Operation(summary = "获取管理员统计数据")
    @GetMapping("/admin")
    public Result<AdminStatistics> getAdminStatistics() {
        try {
            AdminStatistics statistics = statisticsService.getAdminStatistics();
            return Result.success(statistics);
        } catch (Exception e) {
            return Result.error("获取管理员统计数据失败: " + e.getMessage());
        }
    }

    @Operation(summary = "获取投递趋势数据")
    @GetMapping("/trend")
    public Result<List<TrendData>> getApplicationTrend(@RequestParam(defaultValue = "7") Integer days) {
        try {
            List<TrendData> trendData = statisticsService.getApplicationTrend(days);
            return Result.success(trendData);
        } catch (Exception e) {
            return Result.error("获取投递趋势数据失败: " + e.getMessage());
        }
    }

    @Operation(summary = "获取热门职位")
    @GetMapping("/hot-jobs")
    public Result<List<HotJobData>> getHotJobs(@RequestParam(defaultValue = "10") Integer limit) {
        try {
            List<HotJobData> hotJobs = statisticsService.getHotJobs(limit);
            return Result.success(hotJobs);
        } catch (Exception e) {
            return Result.error("获取热门职位失败: " + e.getMessage());
        }
    }

    @Operation(summary = "获取热门企业")
    @GetMapping("/hot-companies")
    public Result<List<HotCompanyData>> getHotCompanies(@RequestParam(defaultValue = "10") Integer limit) {
        try {
            List<HotCompanyData> hotCompanies = statisticsService.getHotCompanies(limit);
            return Result.success(hotCompanies);
        } catch (Exception e) {
            return Result.error("获取热门企业失败: " + e.getMessage());
        }
    }

    @Operation(summary = "获取投递统计数据")
    @GetMapping("/applications")
    public Result<Map<String, Object>> getApplicationStatistics(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        try {
            Map<String, Object> statistics = statisticsService.getApplicationStatistics(startDate, endDate);
            return Result.success(statistics);
        } catch (Exception e) {
            return Result.error("获取投递统计数据失败: " + e.getMessage());
        }
    }
}
