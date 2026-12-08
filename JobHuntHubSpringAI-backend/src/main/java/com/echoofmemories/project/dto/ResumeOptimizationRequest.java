package com.echoofmemories.project.dto;

import lombok.Data;

import jakarta.validation.constraints.NotNull;

@Data
public class ResumeOptimizationRequest {

    @NotNull(message = "简历ID不能为空")
    private Long resumeId;
}
