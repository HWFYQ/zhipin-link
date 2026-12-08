package com.echoofmemories.project.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.echoofmemories.project.dto.AiGenerationResponse;
import com.echoofmemories.project.dto.AiRequest;
import com.echoofmemories.project.dto.AiResponse;
import com.echoofmemories.project.entity.*;
import com.echoofmemories.project.mapper.*;
import com.echoofmemories.project.service.AiService;
import com.echoofmemories.project.service.SmartAiService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SmartAiServiceImpl implements SmartAiService {

    private final AiService aiService;
    private final ResumeMapper resumeMapper;
    private final JobMapper jobMapper;
    private final ApplicationMapper applicationMapper;
    private final JobFavoriteMapper jobFavoriteMapper;
    private final UserMapper userMapper;

    @Override
    public AiGenerationResponse recommendJobs(Long userId, Integer limit) {
        Resume resume = resumeMapper.selectOne(
                new LambdaQueryWrapper<Resume>()
                        .eq(Resume::getUserId, userId)
                        .eq(Resume::getIsDefault, 1)
                        .last("LIMIT 1"));

        if (resume == null) {
            return AiGenerationResponse.failed("请先创建简历");
        }

        List<Application> applications = applicationMapper.selectList(
                new LambdaQueryWrapper<Application>()
                        .eq(Application::getUserId, userId)
                        .last("LIMIT 10"));

        List<JobFavorite> favorites = jobFavoriteMapper.selectList(
                new LambdaQueryWrapper<JobFavorite>()
                        .eq(JobFavorite::getUserId, userId)
                        .last("LIMIT 10"));

        String prompt = buildJobRecommendationPrompt(resume, applications, favorites, limit);

        try {
            AiRequest aiRequest = new AiRequest();
            aiRequest.setPrompt(prompt);
            aiRequest.setUserId(userId);
            aiRequest.setType(AiRequest.AiGenerateType.GENERAL_CONTENT);

            AiResponse aiResponse = aiService.generateContent(aiRequest);

            if (aiResponse != null && StringUtils.hasText(aiResponse.getContent())) {
                return AiGenerationResponse.success(aiResponse.getContent());
            } else {
                return AiGenerationResponse.failed("AI推荐失败，请稍后重试");
            }
        } catch (Exception e) {
            log.error("职位推荐AI调用失败", e);
            return AiGenerationResponse.failed("AI服务暂时不可用");
        }
    }

    @Override
    public AiGenerationResponse recommendCandidates(Long jobId, Long userId, Integer limit) {
        Job job = jobMapper.selectById(jobId);
        if (job == null) {
            return AiGenerationResponse.failed("职位不存在");
        }
        User currentUser = userMapper.selectById(userId);
        if (currentUser == null || !job.getCompanyId().equals(currentUser.getCompanyId())) {
            return AiGenerationResponse.failed("无权限访问该职位");
        }

        List<Application> applications = applicationMapper.selectList(
                new LambdaQueryWrapper<Application>()
                        .eq(Application::getJobId, jobId)
                        .last("LIMIT 20"));

        if (applications.isEmpty()) {
            String noDataResponse = "```json\n[]\n```\n\n该职位暂无投递记录，无法提供候选人推荐。请等待求职者投递简历后再试。";
            return AiGenerationResponse.success(noDataResponse);
        }

        List<Long> resumeIds = new ArrayList<>();
        for (Application app : applications) {
            if (app.getResumeId() != null && !resumeIds.contains(app.getResumeId())) {
                resumeIds.add(app.getResumeId());
            }
        }
        List<Resume> resumes = resumeIds.isEmpty() ? new ArrayList<>() :
                resumeMapper.selectList(new LambdaQueryWrapper<Resume>().in(Resume::getId, resumeIds));

        String prompt = buildCandidateRecommendationPrompt(job, applications, resumes, limit);

        try {
            AiRequest aiRequest = new AiRequest();
            aiRequest.setPrompt(prompt);
            aiRequest.setUserId(userId);
            aiRequest.setType(AiRequest.AiGenerateType.GENERAL_CONTENT);

            AiResponse aiResponse = aiService.generateContent(aiRequest);

            if (aiResponse != null && StringUtils.hasText(aiResponse.getContent())) {
                return AiGenerationResponse.success(aiResponse.getContent());
            } else {
                return AiGenerationResponse.failed("AI推荐失败，请稍后重试");
            }
        } catch (Exception e) {
            System.err.println("候选人推荐AI调用失败: " + e.getMessage());
            return AiGenerationResponse.failed("AI服务暂时不可用");
        }
    }

    @Override
    public AiGenerationResponse intelligentSearch(String query, Long userId) {
        List<Job> allJobs = jobMapper.selectJobsWithCompany(1, 100);

        if (allJobs.isEmpty()) {
            return AiGenerationResponse.failed("暂无职位数据");
        }

        String prompt = buildIntelligentSearchWithJobsPrompt(query, allJobs);

        try {
            AiRequest aiRequest = new AiRequest();
            aiRequest.setPrompt(prompt);
            aiRequest.setUserId(userId);
            aiRequest.setType(AiRequest.AiGenerateType.GENERAL_CONTENT);

            AiResponse aiResponse = aiService.generateContent(aiRequest);

            if (aiResponse != null && StringUtils.hasText(aiResponse.getContent())) {
                return AiGenerationResponse.success(aiResponse.getContent());
            } else {
                return AiGenerationResponse.failed("AI搜索失败，请稍后重试");
            }
        } catch (Exception e) {
            log.error("智能搜索AI调用失败", e);
            return AiGenerationResponse.failed("AI服务暂时不可用");
        }
    }

    @Override
    public AiGenerationResponse analyzeJobMatch(Long resumeId, Long jobId, Long userId) {
        Resume resume = resumeMapper.selectById(resumeId);
        if (resume == null || !resume.getUserId().equals(userId)) {
            return AiGenerationResponse.failed("简历不存在或无权限访问");
        }

        Job job = jobMapper.selectById(jobId);
        if (job == null) {
            return AiGenerationResponse.failed("职位不存在");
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
                return AiGenerationResponse.failed("AI匹配分析失败，请稍后重试");
            }
        } catch (Exception e) {
            log.error("职位匹配分析AI调用失败", e);
            return AiGenerationResponse.failed("AI服务暂时不可用");
        }
    }

    @Override
    public AiGenerationResponse generateInterviewQuestions(Long jobId) {
        Job job = jobMapper.selectById(jobId);
        if (job == null) {
            return AiGenerationResponse.failed("职位不存在");
        }

        String prompt = buildInterviewQuestionsPrompt(job);

        try {
            AiRequest aiRequest = new AiRequest();
            aiRequest.setPrompt(prompt);
            aiRequest.setType(AiRequest.AiGenerateType.GENERAL_CONTENT);

            AiResponse aiResponse = aiService.generateContent(aiRequest);

            if (aiResponse != null && StringUtils.hasText(aiResponse.getContent())) {
                return AiGenerationResponse.success(aiResponse.getContent());
            } else {
                return AiGenerationResponse.failed("AI生成失败，请稍后重试");
            }
        } catch (Exception e) {
            log.error("面试问题生成AI调用失败", e);
            return AiGenerationResponse.failed("AI服务暂时不可用");
        }
    }

    @Override
    public AiGenerationResponse optimizeJobDescription(Long jobId, Long userId) {
        Job job = jobMapper.selectById(jobId);
        if (job == null || !job.getUserId().equals(userId)) {
            return AiGenerationResponse.failed("职位不存在或无权限访问");
        }

        String prompt = buildJobDescriptionOptimizationPrompt(job);

        try {
            AiRequest aiRequest = new AiRequest();
            aiRequest.setPrompt(prompt);
            aiRequest.setUserId(userId);
            aiRequest.setType(AiRequest.AiGenerateType.GENERAL_CONTENT);

            AiResponse aiResponse = aiService.generateContent(aiRequest);

            if (aiResponse != null && StringUtils.hasText(aiResponse.getContent())) {
                return AiGenerationResponse.success(aiResponse.getContent());
            } else {
                return AiGenerationResponse.failed("AI优化失败，请稍后重试");
            }
        } catch (Exception e) {
            log.error("职位描述优化AI调用失败", e);
            return AiGenerationResponse.failed("AI服务暂时不可用");
        }
    }

    @Override
    public AiGenerationResponse analyzeSalaryRange(String jobTitle, String location) {
        String prompt = buildSalaryAnalysisPrompt(jobTitle, location);

        try {
            AiRequest aiRequest = new AiRequest();
            aiRequest.setPrompt(prompt);
            aiRequest.setType(AiRequest.AiGenerateType.GENERAL_CONTENT);

            AiResponse aiResponse = aiService.generateContent(aiRequest);

            if (aiResponse != null && StringUtils.hasText(aiResponse.getContent())) {
                return AiGenerationResponse.success(aiResponse.getContent());
            } else {
                return AiGenerationResponse.failed("AI分析失败，请稍后重试");
            }
        } catch (Exception e) {
            log.error("薪资分析AI调用失败", e);
            return AiGenerationResponse.failed("AI服务暂时不可用");
        }
    }

    @Override
    public AiGenerationResponse analyzeCompetitiveness(Long resumeId, Long userId) {
        Resume resume = resumeMapper.selectById(resumeId);
        if (resume == null || !resume.getUserId().equals(userId)) {
            return AiGenerationResponse.failed("简历不存在或无权限访问");
        }

        String prompt = buildCompetitivenessAnalysisPrompt(resume);

        try {
            AiRequest aiRequest = new AiRequest();
            aiRequest.setPrompt(prompt);
            aiRequest.setUserId(userId);
            aiRequest.setType(AiRequest.AiGenerateType.GENERAL_CONTENT);

            AiResponse aiResponse = aiService.generateContent(aiRequest);

            if (aiResponse != null && StringUtils.hasText(aiResponse.getContent())) {
                return AiGenerationResponse.success(aiResponse.getContent());
            } else {
                return AiGenerationResponse.failed("AI分析失败，请稍后重试");
            }
        } catch (Exception e) {
            log.error("竞争力分析AI调用失败", e);
            return AiGenerationResponse.failed("AI服务暂时不可用");
        }
    }

    private String buildJobRecommendationPrompt(Resume resume, List<Application> applications,
            List<JobFavorite> favorites, Integer limit) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("你是一个专业的职位推荐AI助手。请根据以下求职者信息，推荐").append(limit != null ? limit : 5).append("个最匹配的职位。\n\n");

        prompt.append("求职者简历信息：\n");
        prompt.append("姓名：").append(resume.getName()).append("\n");
        prompt.append("求职意向：").append(resume.getJobIntention()).append("\n");
        prompt.append("期望薪资：").append(resume.getExpectedSalary()).append("\n");
        prompt.append("工作经验：").append(resume.getWorkExperience()).append("\n");
        prompt.append("技能：").append(resume.getSkills()).append("\n");
        prompt.append("教育背景：").append(resume.getEducationExperience()).append("\n\n");

        if (!applications.isEmpty()) {
            prompt.append("最近投递的职位类型：\n");
            applications.stream().limit(5).forEach(app -> {
                prompt.append("- 职位ID：").append(app.getJobId()).append("\n");
            });
            prompt.append("\n");
        }

        if (!favorites.isEmpty()) {
            prompt.append("收藏的职位类型：\n");
            favorites.stream().limit(5).forEach(fav -> {
                prompt.append("- 职位ID：").append(fav.getJobId()).append("\n");
            });
            prompt.append("\n");
        }

        prompt.append("请以JSON数组格式返回推荐结果，每个职位包含：\n");
        prompt.append("1. 推荐职位名称\n");
        prompt.append("2. 推荐理由（50字以内）\n");
        prompt.append("3. 匹配度（百分比）\n");
        prompt.append("4. 关键匹配点（3-5个）\n\n");
        prompt.append("格式示例：\n");
        prompt.append(
                "[{\"jobTitle\":\"前端开发工程师\",\"reason\":\"技能匹配度高\",\"matchRate\":\"85%\",\"keyPoints\":[\"Vue.js经验\",\"项目经验丰富\"]}]");

        return prompt.toString();
    }

    private String buildCandidateRecommendationPrompt(Job job, List<Application> applications,
            List<Resume> resumes, Integer limit) {
        StringBuilder prompt = new StringBuilder();
        int recommendCount = Math.min(limit != null ? limit : 5, resumes.size());
        prompt.append("你是一个专业的候选人推荐AI助手。请根据以下职位要求和真实候选人简历信息，从中推荐")
                .append(recommendCount).append("个最匹配的人选。\n\n");

        prompt.append("职位信息：\n");
        prompt.append("职位名称：").append(job.getTitle()).append("\n");
        prompt.append("职位要求：").append(job.getRequirements()).append("\n");
        prompt.append("学历要求：").append(job.getEducation()).append("\n");
        prompt.append("经验要求：").append(job.getExperience()).append("\n");
        prompt.append("薪资范围：").append(job.getSalaryMin()).append("-").append(job.getSalaryMax()).append("K\n\n");

        prompt.append("===== 以下是真实的候选人简历数据，请严格基于这些数据进行推荐 =====\n\n");
        for (int i = 0; i < resumes.size(); i++) {
            Resume r = resumes.get(i);
            prompt.append("候选人").append(i + 1).append("：\n");
            prompt.append("  简历ID：").append(r.getId()).append("\n");
            prompt.append("  姓名：").append(r.getName()).append("\n");
            prompt.append("  头像：").append(r.getAvatar() != null ? r.getAvatar() : "").append("\n");
            prompt.append("  求职意向：").append(r.getJobIntention()).append("\n");
            prompt.append("  期望薪资：").append(r.getExpectedSalary()).append("\n");
            prompt.append("  技能：").append(r.getSkills()).append("\n");
            prompt.append("  教育经历：").append(r.getEducationExperience()).append("\n");
            prompt.append("  工作经历：").append(r.getWorkExperience()).append("\n\n");
        }

        prompt.append("===== 请严格按以下JSON数组格式返回推荐结果 =====\n");
        prompt.append("要求：\n");
        prompt.append("1. name: 必须使用上面候选人的真实姓名\n");
        prompt.append("2. avatar: 必须使用上面候选人的真实头像URL\n");
        prompt.append("3. position: 使用候选人的求职意向\n");
        prompt.append("4. matchScore: 根据职位要求和候选人技能综合评估的匹配度(0-100整数)\n");
        prompt.append("5. experience: 从候选人工作经历中提取的经验概述\n");
        prompt.append("6. education: 从候选人教育经历中提取的学历信息\n");
        prompt.append("7. expectedSalary: 使用候选人的真实期望薪资\n");
        prompt.append("8. advantages: 基于职位要求分析的匹配优势数组(3-5个)\n");
        prompt.append("9. suggestions: 注意事项数组(1-2个，可为空数组)\n");
        prompt.append("10. resumeId: 必须使用上面候选人的真实简历ID\n\n");
        prompt.append("按匹配度从高到低排序，只返回JSON数组，不要附加其他文字。");

        return prompt.toString();
    }

    private String buildIntelligentSearchWithJobsPrompt(String query, List<Job> jobs) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("你是一个智能职位搜索助手。用户输入了自然语言搜索，请从以下职位列表中筛选出最匹配的职位。\n\n");

        prompt.append("用户搜索：").append(query).append("\n\n");

        prompt.append("可选职位列表：\n");
        for (int i = 0; i < Math.min(jobs.size(), 50); i++) {
            Job job = jobs.get(i);
            String companyName = StringUtils.hasText(job.getCompanyName()) ? job.getCompanyName() : "招聘企业";
            String location = StringUtils.hasText(job.getLocation()) ? job.getLocation() : "不限";
            String experience = StringUtils.hasText(job.getExperience()) ? job.getExperience() : "不限";
            String education = StringUtils.hasText(job.getEducation()) ? job.getEducation() : "不限";

            prompt.append(String.format("%d. 职位：%s | 公司：%s | 地点：%s | 薪资：%d-%dK | 经验：%s | 学历：%s\n",
                    i + 1,
                    job.getTitle(),
                    companyName,
                    location,
                    job.getSalaryMin() != null ? job.getSalaryMin() : 0,
                    job.getSalaryMax() != null ? job.getSalaryMax() : 0,
                    experience,
                    education));
        }

        prompt.append("\n请从以上职位中选择5-10个最匹配用户搜索意图的职位，按匹配度从高到低排序。\n\n");
        prompt.append("返回JSON数组格式，每个职位包含：\n");
        prompt.append("1. jobId：职位在列表中的序号（1-50）\n");
        prompt.append("2. jobTitle：职位名称\n");
        prompt.append("3. companyName：公司名称\n");
        prompt.append("4. location：工作地点\n");
        prompt.append("5. salary：薪资范围（如\"15-25K\"）\n");
        prompt.append("6. experience：经验要求\n");
        prompt.append("7. education：学历要求\n");
        prompt.append("8. matchRate：匹配度百分比\n");
        prompt.append("9. matchReason：匹配原因（简短说明为什么推荐这个职位）\n\n");
        prompt.append("格式示例：\n");
        prompt.append(
                "[{\"jobId\":1,\"jobTitle\":\"前端开发工程师\",\"companyName\":\"阿里巴巴\",\"location\":\"杭州\",\"salary\":\"20-35K\",\"experience\":\"3-5年\",\"education\":\"本科\",\"matchRate\":\"95%\",\"matchReason\":\"职位、地点、薪资完全匹配用户需求\"}]");

        return prompt.toString();
    }

    private String buildJobMatchPrompt(Resume resume, Job job) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("你是一个专业的职位匹配分析AI助手。请分析以下简历与职位的匹配程度。\n\n");

        prompt.append("简历信息：\n");
        prompt.append("姓名：").append(resume.getName()).append("\n");
        prompt.append("工作经验：").append(resume.getWorkExperience()).append("\n");
        prompt.append("教育背景：").append(resume.getEducationExperience()).append("\n");
        prompt.append("技能：").append(resume.getSkills()).append("\n");
        prompt.append("项目经历：").append(resume.getProjectExperience()).append("\n\n");

        prompt.append("职位信息：\n");
        prompt.append("职位名称：").append(job.getTitle()).append("\n");
        prompt.append("职位描述：").append(job.getDescription()).append("\n");
        prompt.append("职位要求：").append(job.getRequirements()).append("\n");
        prompt.append("学历要求：").append(job.getEducation()).append("\n");
        prompt.append("经验要求：").append(job.getExperience()).append("\n\n");

        prompt.append("请以JSON格式返回分析结果，包含：\n");
        prompt.append("1. 匹配度（matchRate）：整体匹配百分比\n");
        prompt.append("2. 匹配等级（matchLevel）：优秀/良好/一般/较低\n");
        prompt.append("3. 优势分析（strengths）：候选人的优势点数组（3-5个）\n");
        prompt.append("4. 差距分析（gaps）：需要提升的方面数组（2-3个）\n");
        prompt.append("5. 面试建议（interviewTips）：针对该职位的面试准备建议数组（3-5个）\n");
        prompt.append("6. 综合评价（summary）：100字以内的综合评价\n\n");
        prompt.append("格式示例：\n");
        prompt.append(
                "{\"matchRate\":\"85%\",\"matchLevel\":\"良好\",\"strengths\":[\"技术栈匹配\"],\"gaps\":[\"项目经验不足\"],\"interviewTips\":[\"准备项目案例\"],\"summary\":\"整体匹配度较高\"}");

        return prompt.toString();
    }

    private String buildInterviewQuestionsPrompt(Job job) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("你是一个专业的面试官AI助手。请根据以下职位信息，生成10个常见面试问题。\n\n");

        prompt.append("职位信息：\n");
        prompt.append("职位名称：").append(job.getTitle()).append("\n");
        prompt.append("职位描述：").append(job.getDescription()).append("\n");
        prompt.append("职位要求：").append(job.getRequirements()).append("\n\n");

        prompt.append("请以JSON数组格式返回面试问题，每个问题包含：\n");
        prompt.append("1. 问题类型（type）：技术/行为/项目/综合\n");
        prompt.append("2. 问题内容（question）\n");
        prompt.append("3. 考察点（focus）：该问题主要考察什么\n");
        prompt.append("4. 回答建议（tip）：简短的回答思路提示\n\n");
        prompt.append("格式示例：\n");
        prompt.append("[{\"type\":\"技术\",\"question\":\"请介绍Vue的生命周期\",\"focus\":\"基础知识\",\"tip\":\"按顺序说明各阶段\"}]");

        return prompt.toString();
    }

    private String buildJobDescriptionOptimizationPrompt(Job job) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("你是一个专业的职位描述优化AI助手。请分析以下职位描述并给出优化建议。\n\n");

        prompt.append("职位信息：\n");
        prompt.append("职位名称：").append(job.getTitle()).append("\n");
        prompt.append("职位描述：").append(job.getDescription()).append("\n");
        prompt.append("职位要求：").append(job.getRequirements()).append("\n\n");

        prompt.append("请以JSON格式返回优化建议，包含：\n");
        prompt.append("1. 吸引力评分（attractiveness）：1-10分\n");
        prompt.append("2. 优化建议（suggestions）：具体的优化建议数组（5-8个）\n");
        prompt.append("3. 关键词建议（keywords）：建议添加的热门关键词数组\n");
        prompt.append("4. 优化后的职位描述（optimizedDescription）：优化后的完整描述\n");
        prompt.append("5. 优化后的职位要求（optimizedRequirements）：优化后的完整要求\n\n");
        prompt.append("格式示例：\n");
        prompt.append(
                "{\"attractiveness\":7,\"suggestions\":[\"增加福利待遇描述\"],\"keywords\":[\"弹性工作\"],\"optimizedDescription\":\"...\",\"optimizedRequirements\":\"...\"}");

        return prompt.toString();
    }

    private String buildSalaryAnalysisPrompt(String jobTitle, String location) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("你是一个专业的薪资分析AI助手。请分析以下职位在指定地区的薪资范围。\n\n");

        prompt.append("职位名称：").append(jobTitle).append("\n");
        prompt.append("工作地点：").append(location).append("\n\n");

        prompt.append("请以JSON格式返回分析结果，包含：\n");
        prompt.append("1. 薪资范围（salaryRange）：推荐的薪资范围（如\"15k-25k\"）\n");
        prompt.append("2. 市场平均（marketAverage）：市场平均薪资\n");
        prompt.append("3. 分位数据（percentiles）：包含p25、p50、p75的薪资数据\n");
        prompt.append("4. 影响因素（factors）：影响薪资的主要因素数组\n");
        prompt.append("5. 趋势分析（trend）：薪资趋势（上升/稳定/下降）\n");
        prompt.append("6. 建议（advice）：薪资谈判建议\n\n");
        prompt.append("格式示例：\n");
        prompt.append(
                "{\"salaryRange\":\"15k-25k\",\"marketAverage\":\"20k\",\"percentiles\":{\"p25\":\"15k\",\"p50\":\"20k\",\"p75\":\"25k\"},\"factors\":[\"工作经验\"],\"trend\":\"上升\",\"advice\":\"根据经验适当提高\"}");

        return prompt.toString();
    }

    private String buildCompetitivenessAnalysisPrompt(Resume resume) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("你是一个专业的求职竞争力分析AI助手。请分析以下简历的市场竞争力。\n\n");

        prompt.append("简历信息：\n");
        prompt.append("姓名：").append(resume.getName()).append("\n");
        prompt.append("求职意向：").append(resume.getJobIntention()).append("\n");
        prompt.append("工作经验：").append(resume.getWorkExperience()).append("\n");
        prompt.append("教育背景：").append(resume.getEducationExperience()).append("\n");
        prompt.append("技能：").append(resume.getSkills()).append("\n");
        prompt.append("项目经历：").append(resume.getProjectExperience()).append("\n\n");

        prompt.append("请以JSON格式返回分析结果，包含：\n");
        prompt.append("1. 竞争力评分（score）：1-100分\n");
        prompt.append("2. 竞争力等级（level）：优秀/良好/中等/较弱\n");
        prompt.append("3. 核心优势（strengths）：核心竞争优势数组（3-5个）\n");
        prompt.append("4. 提升建议（improvements）：提升竞争力的建议数组（3-5个）\n");
        prompt.append("5. 适合行业（suitableIndustries）：适合的行业数组\n");
        prompt.append("6. 薪资预期（salaryExpectation）：合理的薪资预期范围\n");
        prompt.append("7. 综合评价（summary）：150字以内的综合评价\n\n");
        prompt.append("格式示例：\n");
        prompt.append(
                "{\"score\":75,\"level\":\"良好\",\"strengths\":[\"技术全面\"],\"improvements\":[\"增加项目经验\"],\"suitableIndustries\":[\"互联网\"],\"salaryExpectation\":\"15k-25k\",\"summary\":\"整体竞争力较强\"}");

        return prompt.toString();
    }
}
