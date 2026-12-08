package com.echoofmemories.project.dto;

import lombok.Data;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Data
public class InterviewRequest {

    private Long id;

    @NotNull(message = "投递记录ID不能为空")
    private Long applicationId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime interviewTime;

    private String interviewLocation;

    private String interviewType;

    private String contactPerson;

    private String contactPhone;

    private String notes;
}
