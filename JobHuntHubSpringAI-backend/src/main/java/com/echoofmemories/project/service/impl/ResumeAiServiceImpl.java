package com.echoofmemories.project.service.impl;

import com.echoofmemories.project.dto.AiGenerationResponse;
import com.echoofmemories.project.dto.AiRequest;
import com.echoofmemories.project.dto.AiResponse;
import com.echoofmemories.project.entity.Job;
import com.echoofmemories.project.entity.Resume;
import com.echoofmemories.project.exception.CustomException;
import com.echoofmemories.project.mapper.JobMapper;
import com.echoofmemories.project.mapper.ResumeMapper;
import com.echoofmemories.project.service.AiService;
import com.echoofmemories.project.service.ResumeAiService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResumeAiServiceImpl implements ResumeAiService {

    private final AiService aiService;
    private final ResumeMapper resumeMapper;
    private final JobMapper jobMapper;

    @Override
    public AiGenerationResponse optimizeResume(Long resumeId, Long userId) {
        Resume resume = resumeMapper.selectById(resumeId);
        if (resume == null || !resume.getUserId().equals(userId)) {
            throw new CustomException("简历不存在或无权限访问");
        }

        String prompt = buildResumeOptimizationPrompt(resume);

        try {
            AiRequest aiRequest = new AiRequest();
            aiRequest.setPrompt(prompt);
            aiRequest.setUserId(userId);
            aiRequest.setType(AiRequest.AiGenerateType.GENERAL_CONTENT);

            AiResponse aiResponse = aiService.generateContent(aiRequest);

            if (aiResponse != null && StringUtils.hasText(aiResponse.getContent())) {
                return AiGenerationResponse.success(aiResponse.getContent());
            } else {
                return AiGenerationResponse.failed("AI生成失败，请稍后重试");
            }
        } catch (Exception e) {
            log.error("简历优化AI调用失败", e);
            return AiGenerationResponse.failed("AI服务暂时不可用");
        }
    }

    @Override
    public AiGenerationResponse generateSelfEvaluation(Long resumeId, Long userId) {
        Resume resume = resumeMapper.selectById(resumeId);
        if (resume == null || !resume.getUserId().equals(userId)) {
            throw new CustomException("简历不存在或无权限访问");
        }

        String prompt = buildSelfEvaluationPrompt(resume);

        try {
            AiRequest aiRequest = new AiRequest();
            aiRequest.setPrompt(prompt);
            aiRequest.setUserId(userId);
            aiRequest.setType(AiRequest.AiGenerateType.GENERAL_CONTENT);

            AiResponse aiResponse = aiService.generateContent(aiRequest);

            if (aiResponse != null && StringUtils.hasText(aiResponse.getContent())) {
                return AiGenerationResponse.success(aiResponse.getContent());
            } else {
                return AiGenerationResponse.failed("AI生成失败，请稍后重试");
            }
        } catch (Exception e) {
            log.error("自我评价生成AI调用失败", e);
            return AiGenerationResponse.failed("AI服务暂时不可用");
        }
    }

    @Override
    public AiGenerationResponse analyzeJobMatch(Long resumeId, Long jobId, Long userId) {
        Resume resume = resumeMapper.selectById(resumeId);
        if (resume == null || !resume.getUserId().equals(userId)) {
            throw new CustomException("简历不存在或无权限访问");
        }

        Job job = jobMapper.selectById(jobId);
        if (job == null) {
            throw new CustomException("职位不存在");
        }

        String prompt = buildJobMatchPrompt(resume, job);

        try {
            AiRequest aiRequest = new AiRequest();
            aiRequest.setPrompt(prompt);
            aiRequest.setUserId(userId);
            aiRequest.setType(AiRequest.AiGenerateType.GENERAL_CONTENT);

            AiResponse aiResponse = aiService.generateContent(aiRequest);

            if (aiResponse != null && StringUtils.hasText(aiResponse.getContent())) {
                return AiGenerationResponse.success(aiResponse.getContent());
            } else {
                return AiGenerationResponse.failed("AI生成失败，请稍后重试");
            }
        } catch (Exception e) {
            log.error("职位匹配分析AI调用失败", e);
            return AiGenerationResponse.failed("AI服务暂时不可用");
        }
    }

    private String buildResumeOptimizationPrompt(Resume resume) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("请作为一名资深的职业规划顾问，对以下简历进行全面分析并给出优化建议。\n\n");
        prompt.append("简历信息：\n");
        prompt.append("姓名：").append(resume.getName()).append("\n");
        prompt.append("求职意向：").append(resume.getJobIntention()).append("\n");
        prompt.append("期望薪资：").append(resume.getExpectedSalary()).append("\n");

        if (StringUtils.hasText(resume.getEducationExperience())) {
            prompt.append("教育经历：").append(resume.getEducationExperience()).append("\n");
        }
        if (StringUtils.hasText(resume.getWorkExperience())) {
            prompt.append("工作经历：").append(resume.getWorkExperience()).append("\n");
        }
        if (StringUtils.hasText(resume.getProjectExperience())) {
            prompt.append("项目经历：").append(resume.getProjectExperience()).append("\n");
        }
        if (StringUtils.hasText(resume.getSkills())) {
            prompt.append("技能特长：").append(resume.getSkills()).append("\n");
        }
        if (StringUtils.hasText(resume.getSelfEvaluation())) {
            prompt.append("自我评价：").append(resume.getSelfEvaluation()).append("\n");
        }

        prompt.append("\n请从以下维度给出优化建议：\n");
        prompt.append("1. 格式与排版：简历的整体结构和可读性\n");
        prompt.append("2. 内容完整性：缺失的关键信息或需要补充的内容\n");
        prompt.append("3. 关键词优化：针对求职意向应该突出的关键词\n");
        prompt.append("4. 经历描述：工作和项目经历的描述是否专业、量化\n");
        prompt.append("5. 技能匹配：技能是否与求职意向匹配\n");
        prompt.append("\n请给出具体、可操作的建议，每个维度至少2-3条建议。");

        return prompt.toString();
    }

    private String buildSelfEvaluationPrompt(Resume resume) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("请根据以下简历信息，生成一段专业的自我评价（200-300字）。\n\n");
        prompt.append("简历信息：\n");
        prompt.append("姓名：").append(resume.getName()).append("\n");
        prompt.append("求职意向：").append(resume.getJobIntention()).append("\n");

        if (StringUtils.hasText(resume.getEducationExperience())) {
            prompt.append("教育经历：").append(resume.getEducationExperience()).append("\n");
        }
        if (StringUtils.hasText(resume.getWorkExperience())) {
            prompt.append("工作经历：").append(resume.getWorkExperience()).append("\n");
        }
        if (StringUtils.hasText(resume.getProjectExperience())) {
            prompt.append("项目经历：").append(resume.getProjectExperience()).append("\n");
        }
        if (StringUtils.hasText(resume.getSkills())) {
            prompt.append("技能特长：").append(resume.getSkills()).append("\n");
        }

        prompt.append("\n要求：\n");
        prompt.append("1. 突出核心优势和专业能力\n");
        prompt.append("2. 结合工作经历和项目经验\n");
        prompt.append("3. 体现与求职意向的匹配度\n");
        prompt.append("4. 语言专业、简洁、有说服力\n");
        prompt.append("5. 控制在200-300字\n");

        return prompt.toString();
    }

    private String buildJobMatchPrompt(Resume resume, Job job) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("请分析以下简历与职位的匹配度，并给出详细分析报告。\n\n");

        prompt.append("简历信息：\n");
        prompt.append("姓名：").append(resume.getName()).append("\n");
        prompt.append("求职意向：").append(resume.getJobIntention()).append("\n");
        prompt.append("期望薪资：").append(resume.getExpectedSalary()).append("\n");

        if (StringUtils.hasText(resume.getEducationExperience())) {
            prompt.append("教育经历：").append(resume.getEducationExperience()).append("\n");
        }
        if (StringUtils.hasText(resume.getWorkExperience())) {
            prompt.append("工作经历：").append(resume.getWorkExperience()).append("\n");
        }
        if (StringUtils.hasText(resume.getSkills())) {
            prompt.append("技能特长：").append(resume.getSkills()).append("\n");
        }

        prompt.append("\n职位信息：\n");
        prompt.append("职位名称：").append(job.getTitle()).append("\n");
        prompt.append("工作地点：").append(job.getLocation()).append("\n");
        prompt.append("薪资范围：").append(job.getSalaryMin()).append("K-").append(job.getSalaryMax()).append("K\n");
        prompt.append("学历要求：").append(job.getEducation()).append("\n");
        prompt.append("经验要求：").append(job.getExperience()).append("\n");

        if (StringUtils.hasText(job.getDescription())) {
            prompt.append("职位描述：").append(job.getDescription()).append("\n");
        }
        if (StringUtils.hasText(job.getRequirements())) {
            prompt.append("职位要求：").append(job.getRequirements()).append("\n");
        }

        prompt.append("\n请从以下方面进行分析：\n");
        prompt.append("1. 匹配度评分（0-100分）\n");
        prompt.append("2. 优势分析：简历中符合职位要求的优势点\n");
        prompt.append("3. 不足分析：简历中与职位要求存在差距的地方\n");
        prompt.append("4. 改进建议：如何提升匹配度的具体建议\n");
        prompt.append("\n请给出专业、客观的分析。");

        return prompt.toString();
    }
}
