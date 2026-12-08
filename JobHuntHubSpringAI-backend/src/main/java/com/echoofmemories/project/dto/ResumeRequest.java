package com.echoofmemories.project.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

@Data
public class ResumeRequest {

    private Long id;

    @NotBlank(message = "简历名称不能为空")
    private String name;

    private BasicInfo basicInfo;

    private List<Education> education;

    private List<WorkExperience> workExperience;

    private List<ProjectExperience> projectExperience;

    private String skills;

    private String selfEvaluation;

    private Integer status;

    @Data
    public static class BasicInfo {
        private String name;
        private String gender;
        private String birthdate;
        private String phone;
        private String email;
        private String location;
        private String jobIntention;
    }

    @Data
    public static class Education {
        private String school;
        private String major;
        private String degree;
        private String startDate;
        private String endDate;
    }

    @Data
    public static class WorkExperience {
        private String company;
        private String position;
        private String startDate;
        private String endDate;
        private String description;
    }

    @Data
    public static class ProjectExperience {
        private String name;
        private String role;
        private String startDate;
        private String endDate;
        private String description;
    }
}
