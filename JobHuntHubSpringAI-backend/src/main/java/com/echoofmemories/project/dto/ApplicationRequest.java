package com.echoofmemories.project.dto;

import lombok.Data;

import jakarta.validation.constraints.NotNull;

@Data
public class ApplicationRequest {

    @NotNull(message = "职位ID不能为空")
    private Long jobId;

    @NotNull(message = "简历ID不能为空")
    private Long resumeId;
}
