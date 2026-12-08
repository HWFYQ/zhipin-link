package com.echoofmemories.project.dto;

import lombok.Data;

@Data
public class HotCompanyData {

    private Long companyId;

    private String companyName;

    private String companyLogo;

    private String industry;

    private Long jobCount;

    private Long applicationCount;
}
