package com.echoofmemories.project.controller;

import com.echoofmemories.project.common.Result;
import com.echoofmemories.project.dto.ResumeRequest;
import com.echoofmemories.project.entity.Resume;
import com.echoofmemories.project.security.SecurityUtils;
import com.echoofmemories.project.service.ResumeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@Tag(name = "简历管理", description = "简历相关接口")
@RestController
@RequestMapping("/resume")
@RequiredArgsConstructor
public class ResumeController {

    private final ResumeService resumeService;
    private final ObjectMapper objectMapper;

    @Operation(summary = "查询个人简历列表")
    @GetMapping("/list")
    public Result<List<Resume>> getResumeList() {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            List<Resume> resumes = resumeService.getResumesByUserId(userId);
            return Result.success(resumes);
        } catch (Exception e) {
            return Result.error("查询简历列表失败: " + e.getMessage());
        }
    }

    @Operation(summary = "根据ID查询简历详情")
    @GetMapping("/{id}")
    public Result<Resume> getResumeById(@PathVariable Long id) {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            Resume resume = resumeService.getResumeById(id, userId);
            return Result.success(resume);
        } catch (Exception e) {
            return Result.error("查询简历详情失败: " + e.getMessage());
        }
    }

    @Operation(summary = "招聘者查看简历详情")
    @GetMapping("/view/{id}")
    public Result<Resume> viewResumeById(@PathVariable Long id) {
        try {
            Resume resume = resumeService.getResumeByIdForRecruiter(id);
            return Result.success(resume);
        } catch (Exception e) {
            return Result.error("查询简历详情失败: " + e.getMessage());
        }
    }

    @Operation(summary = "创建简历")
    @PostMapping
    public Result<String> createResume(@Valid @RequestBody ResumeRequest request) {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            Resume resume = convertRequestToEntity(request);
            boolean success = resumeService.createResume(resume, userId);
            return success ? Result.success("创建简历成功") : Result.error("创建简历失败");
        } catch (Exception e) {
            return Result.error("创建简历失败: " + e.getMessage());
        }
    }

    @Operation(summary = "更新简历")
    @PutMapping
    public Result<String> updateResume(@Valid @RequestBody ResumeRequest request) {
        try {
            if (request.getId() == null) {
                return Result.error("简历ID不能为空");
            }
            Long userId = SecurityUtils.getCurrentUserId();
            Resume resume = convertRequestToEntity(request);
            boolean success = resumeService.updateResume(resume, userId);
            return success ? Result.success("更新简历成功") : Result.error("更新简历失败");
        } catch (Exception e) {
            return Result.error("更新简历失败: " + e.getMessage());
        }
    }

    @Operation(summary = "删除简历")
    @DeleteMapping("/{id}")
    public Result<String> deleteResume(@PathVariable Long id) {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            boolean success = resumeService.deleteResume(id, userId);
            return success ? Result.success("删除简历成功") : Result.error("删除简历失败");
        } catch (Exception e) {
            return Result.error("删除简历失败: " + e.getMessage());
        }
    }

    @Operation(summary = "设置默认简历")
    @PutMapping("/default/{id}")
    public Result<String> setDefaultResume(@PathVariable Long id) {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            boolean success = resumeService.setDefaultResume(id, userId);
            return success ? Result.success("设置默认简历成功") : Result.error("设置默认简历失败");
        } catch (Exception e) {
            return Result.error("设置默认简历失败: " + e.getMessage());
        }
    }

    @Operation(summary = "获取默认简历")
    @GetMapping("/default")
    public Result<Resume> getDefaultResume() {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            Resume resume = resumeService.getDefaultResume(userId);
            if (resume == null) {
                return Result.error("暂无默认简历");
            }
            return Result.success(resume);
        } catch (Exception e) {
            return Result.error("查询默认简历失败: " + e.getMessage());
        }
    }

    private Resume convertRequestToEntity(ResumeRequest request) throws Exception {
        Resume resume = new Resume();
        resume.setId(request.getId());
        resume.setName(request.getName());

        if (request.getBasicInfo() != null) {
            ResumeRequest.BasicInfo basicInfo = request.getBasicInfo();
            resume.setName(basicInfo.getName() != null ? basicInfo.getName() : request.getName());
            resume.setGender(basicInfo.getGender());
            resume.setPhone(basicInfo.getPhone());
            resume.setEmail(basicInfo.getEmail());
            resume.setJobIntention(basicInfo.getJobIntention());
        }

        if (request.getEducation() != null && !request.getEducation().isEmpty()) {
            resume.setEducationExperience(objectMapper.writeValueAsString(request.getEducation()));
        }

        if (request.getWorkExperience() != null && !request.getWorkExperience().isEmpty()) {
            resume.setWorkExperience(objectMapper.writeValueAsString(request.getWorkExperience()));
        }

        if (request.getProjectExperience() != null && !request.getProjectExperience().isEmpty()) {
            resume.setProjectExperience(objectMapper.writeValueAsString(request.getProjectExperience()));
        }

        resume.setSkills(request.getSkills());
        resume.setSelfEvaluation(request.getSelfEvaluation());
        resume.setStatus(request.getStatus());

        return resume;
    }
}
