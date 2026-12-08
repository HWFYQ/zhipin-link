package com.echoofmemories.project.dto;

import lombok.Data;

import jakarta.validation.constraints.NotNull;

@Data
public class UpdateCertificationStatusRequest {

    @NotNull(message = "企业ID不能为空")
    private Long companyId;

    @NotNull(message = "认证状态不能为空")
    private Integer status;
}
