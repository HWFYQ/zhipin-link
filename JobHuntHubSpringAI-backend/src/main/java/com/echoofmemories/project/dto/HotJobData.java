package com.echoofmemories.project.dto;

import lombok.Data;

@Data
public class HotJobData {

    private Long jobId;

    private String jobTitle;

    private String companyName;

    private Long viewCount;

    private Long applicationCount;
}
