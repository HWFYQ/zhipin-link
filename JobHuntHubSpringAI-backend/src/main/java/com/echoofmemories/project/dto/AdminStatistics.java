package com.echoofmemories.project.dto;

import lombok.Data;

@Data
public class AdminStatistics {

    private Long userCount;

    private Long jobseekerCount;

    private Long recruiterCount;

    private Long adminCount;

    private Long newUsersToday;

    private Long weekNewUsers;

    private Long activeUsers;

    private Long companyCount;

    private Long certifiedCompanyCount;

    private Long newCompaniesToday;

    private Long jobCount;

    private Long activeJobCount;

    private Long pausedJobCount;

    private Long closedJobCount;

    private Long newJobsToday;

    private Long applicationCount;

    private Long pendingApplications;

    private Long hiredApplications;

    private Long newApplicationsToday;

    private Long interviewCount;

    private Long resumeCount;

    private Long onlineUsers;

    private Long pendingCertifications;

    private Long pendingJobs;
}
