package com.echoofmemories.project.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.echoofmemories.project.common.Result;
import com.echoofmemories.project.dto.JobRequest;
import com.echoofmemories.project.dto.UpdateJobStatusRequest;
import com.echoofmemories.project.entity.Job;
import com.echoofmemories.project.security.SecurityUtils;
import com.echoofmemories.project.service.JobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Tag(name = "职位管理", description = "职位相关接口")
@RestController
@RequestMapping("/job")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;

    @Operation(summary = "分页查询职位列表")
    @GetMapping("/page")
    public Result<IPage<Job>> getJobPage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) Integer salaryMin,
            @RequestParam(required = false) Integer salaryMax,
            @RequestParam(required = false) String companyName,
            @RequestParam(required = false) String jobType,
            @RequestParam(required = false) String education,
            @RequestParam(required = false) String experience,
            @RequestParam(required = false) Integer status) {
        try {
            IPage<Job> jobPage = jobService.getJobPage(page, pageSize, title, location,
                    salaryMin, salaryMax, companyName,
                    jobType, education, experience, status);
            return Result.success(jobPage);
        } catch (Exception e) {
            return Result.error("查询职位列表失败: " + e.getMessage());
        }
    }

    @Operation(summary = "查询当前招聘者职位列表")
    @GetMapping("/my")
    public Result<IPage<Job>> getMyJobPage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Integer status) {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            IPage<Job> jobPage = jobService.getMyJobPage(page, pageSize, title, status, userId);
            return Result.success(jobPage);
        } catch (Exception e) {
            return Result.error("查询我的职位列表失败: " + e.getMessage());
        }
    }

    @Operation(summary = "根据ID查询职位详情")
    @GetMapping("/{id}")
    public Result<Job> getJobById(@PathVariable Long id) {
        try {
            Job job = jobService.getJobWithDetails(id);
            if (job == null) {
                return Result.error("职位不存在");
            }
            jobService.incrementViewCount(id);
            return Result.success(job);
        } catch (Exception e) {
            return Result.error("查询职位详情失败: " + e.getMessage());
        }
    }

    @Operation(summary = "发布职位")
    @PostMapping
    public Result<String> createJob(@Valid @RequestBody JobRequest request) {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            Job job = new Job();
            BeanUtils.copyProperties(request, job);
            boolean success = jobService.createJob(job, userId);
            return success ? Result.success("发布职位成功") : Result.error("发布职位失败");
        } catch (Exception e) {
            return Result.error("发布职位失败: " + e.getMessage());
        }
    }

    @Operation(summary = "更新职位信息")
    @PutMapping
    public Result<String> updateJob(@Valid @RequestBody JobRequest request) {
        try {
            if (request.getId() == null) {
                return Result.error("职位ID不能为空");
            }
            Long userId = SecurityUtils.getCurrentUserId();
            Job job = new Job();
            BeanUtils.copyProperties(request, job);
            boolean success = jobService.updateJob(job, userId);
            return success ? Result.success("更新职位信息成功") : Result.error("更新职位信息失败");
        } catch (Exception e) {
            return Result.error("更新职位信息失败: " + e.getMessage());
        }
    }

    @Operation(summary = "删除职位")
    @DeleteMapping("/{id}")
    public Result<String> deleteJob(@PathVariable Long id) {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            boolean success = jobService.deleteJob(id, userId);
            return success ? Result.success("删除职位成功") : Result.error("删除职位失败");
        } catch (Exception e) {
            return Result.error("删除职位失败: " + e.getMessage());
        }
    }

    @Operation(summary = "更新职位状态")
    @PutMapping("/status")
    public Result<String> updateJobStatus(@Valid @RequestBody UpdateJobStatusRequest request) {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            boolean success = jobService.updateJobStatus(request.getJobId(), request.getStatus(), userId);
            return success ? Result.success("更新职位状态成功") : Result.error("更新职位状态失败");
        } catch (Exception e) {
            return Result.error("更新职位状态失败: " + e.getMessage());
        }
    }

    @Operation(summary = "查询热门职位")
    @GetMapping("/hot")
    public Result<IPage<Job>> getHotJobs(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(defaultValue = "create_time") String orderBy) {
        try {
            IPage<Job> jobPage = jobService.getHotJobs(page, pageSize, orderBy);
            return Result.success(jobPage);
        } catch (Exception e) {
            return Result.error("查询热门职位失败: " + e.getMessage());
        }
    }
}
