package com.echoofmemories.project.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;

@Data
public class CompanyRequest {

    private Long id;

    @NotBlank(message = "企业名称不能为空")
    private String name;

    private String logo;

    private String industry;

    private String scale;

    private String intro;

    private String address;

    private String contactPerson;

    private String contactPhone;

    private String website;
}
