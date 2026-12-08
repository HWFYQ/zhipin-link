package com.echoofmemories.project.service;

import com.echoofmemories.project.dto.*;

import java.util.List;

public interface StatisticsService {

    JobseekerStatistics getJobseekerStatistics(Long userId);

    RecruiterStatistics getRecruiterStatistics(Long userId);

    AdminStatistics getAdminStatistics();

    List<TrendData> getApplicationTrend(Integer days);

    List<HotJobData> getHotJobs(Integer limit);

    List<HotCompanyData> getHotCompanies(Integer limit);

    java.util.Map<String, Object> getApplicationStatistics(String startDate, String endDate);
}
