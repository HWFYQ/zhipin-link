package com.echoofmemories.project.service;

import com.echoofmemories.project.dto.AiGenerationResponse;

public interface ResumeAiService {

    AiGenerationResponse optimizeResume(Long resumeId, Long userId);

    AiGenerationResponse generateSelfEvaluation(Long resumeId, Long userId);

    AiGenerationResponse analyzeJobMatch(Long resumeId, Long jobId, Long userId);
}
