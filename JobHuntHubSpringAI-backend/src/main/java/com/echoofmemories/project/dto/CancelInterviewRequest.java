package com.echoofmemories.project.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
public class CancelInterviewRequest {

    @NotNull(message = "面试ID不能为空")
    private Long interviewId;

    @NotBlank(message = "取消原因不能为空")
    private String cancelReason;
}
