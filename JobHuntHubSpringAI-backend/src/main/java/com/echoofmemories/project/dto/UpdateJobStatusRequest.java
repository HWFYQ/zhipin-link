package com.echoofmemories.project.dto;

import lombok.Data;

import jakarta.validation.constraints.NotNull;

@Data
public class UpdateJobStatusRequest {

    @NotNull(message = "职位ID不能为空")
    private Long jobId;

    @NotNull(message = "职位状态不能为空")
    private Integer status;
}
