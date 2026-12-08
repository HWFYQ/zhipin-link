package com.echoofmemories.project.dto;

import lombok.Data;

import jakarta.validation.constraints.NotNull;

@Data
public class UpdateApplicationStatusRequest {

    @NotNull(message = "投递ID不能为空")
    private Long applicationId;

    @NotNull(message = "投递状态不能为空")
    private Integer status;
}
