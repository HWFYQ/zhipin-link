package com.echoofmemories.project.service;

import com.echoofmemories.project.dto.AiGenerationResponse;

public interface SmartAiService {

    AiGenerationResponse recommendJobs(Long userId, Integer limit);

    AiGenerationResponse recommendCandidates(Long jobId, Long userId, Integer limit);

    AiGenerationResponse intelligentSearch(String query, Long userId);

    AiGenerationResponse analyzeJobMatch(Long resumeId, Long jobId, Long userId);

    AiGenerationResponse generateInterviewQuestions(Long jobId);

    AiGenerationResponse optimizeJobDescription(Long jobId, Long userId);

    AiGenerationResponse analyzeSalaryRange(String jobTitle, String location);

    AiGenerationResponse analyzeCompetitiveness(Long resumeId, Long userId);
}
