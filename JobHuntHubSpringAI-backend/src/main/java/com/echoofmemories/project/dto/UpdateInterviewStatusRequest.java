package com.echoofmemories.project.dto;

import lombok.Data;

import jakarta.validation.constraints.NotNull;

@Data
public class UpdateInterviewStatusRequest {

    @NotNull(message = "面试ID不能为空")
    private Long interviewId;

    @NotNull(message = "面试状态不能为空")
    private Integer status;
}
