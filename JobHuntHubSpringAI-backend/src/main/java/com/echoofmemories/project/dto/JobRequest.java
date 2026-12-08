package com.echoofmemories.project.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
public class JobRequest {

    private Long id;

    @NotBlank(message = "职位名称不能为空")
    private String title;

    @NotNull(message = "企业ID不能为空")
    private Long companyId;

    private Integer salaryMin;

    private Integer salaryMax;

    private String location;

    private String jobType;

    private String education;

    private String experience;

    private String description;

    private String requirements;

    private Integer status;
}
