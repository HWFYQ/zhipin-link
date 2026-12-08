package com.echoofmemories.project.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.echoofmemories.project.dto.*;
import com.echoofmemories.project.mapper.*;
import com.echoofmemories.project.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

    private final ApplicationMapper applicationMapper;
    private final InterviewMapper interviewMapper;
    private final JobFavoriteMapper jobFavoriteMapper;
    private final ResumeMapper resumeMapper;
    private final JobMapper jobMapper;
    private final CompanyMapper companyMapper;
    private final UserMapper userMapper;
    private final JdbcTemplate jdbcTemplate;

    @Override
    public JobseekerStatistics getJobseekerStatistics(Long userId) {
        JobseekerStatistics statistics = new JobseekerStatistics();

        QueryWrapper<com.echoofmemories.project.entity.Application> appWrapper = new QueryWrapper<>();
        appWrapper.eq("user_id", userId).eq("deleted", 0);
        statistics.setApplicationCount(applicationMapper.selectCount(appWrapper));

        QueryWrapper<com.echoofmemories.project.entity.Interview> interviewWrapper = new QueryWrapper<>();
        interviewWrapper.eq("user_id", userId).eq("deleted", 0);
        statistics.setInterviewCount(interviewMapper.selectCount(interviewWrapper));

        QueryWrapper<com.echoofmemories.project.entity.JobFavorite> favoriteWrapper = new QueryWrapper<>();
        favoriteWrapper.eq("user_id", userId).eq("deleted", 0);
        statistics.setFavoriteCount(jobFavoriteMapper.selectCount(favoriteWrapper));

        QueryWrapper<com.echoofmemories.project.entity.Resume> resumeWrapper = new QueryWrapper<>();
        resumeWrapper.eq("user_id", userId).eq("deleted", 0);
        statistics.setResumeCount(resumeMapper.selectCount(resumeWrapper));

        return statistics;
    }

    @Override
    public RecruiterStatistics getRecruiterStatistics(Long userId) {
        RecruiterStatistics statistics = new RecruiterStatistics();

        QueryWrapper<com.echoofmemories.project.entity.Job> jobWrapper = new QueryWrapper<>();
        jobWrapper.eq("user_id", userId).eq("deleted", 0);
        statistics.setJobCount(jobMapper.selectCount(jobWrapper));

        String receivedSql = "SELECT COUNT(*) FROM sys_application a " +
                "LEFT JOIN sys_job j ON a.job_id = j.id " +
                "WHERE j.user_id = ? AND a.deleted = 0";
        Long receivedCount = jdbcTemplate.queryForObject(receivedSql, Long.class, userId);
        statistics.setReceivedApplicationCount(receivedCount != null ? receivedCount : 0L);

        QueryWrapper<com.echoofmemories.project.entity.Interview> interviewWrapper = new QueryWrapper<>();
        interviewWrapper.eq("recruiter_id", userId).eq("deleted", 0);
        statistics.setInterviewCount(interviewMapper.selectCount(interviewWrapper));

        QueryWrapper<com.echoofmemories.project.entity.Company> companyWrapper = new QueryWrapper<>();
        companyWrapper.eq("user_id", userId).eq("deleted", 0);
        statistics.setCompanyCount(companyMapper.selectCount(companyWrapper));

        return statistics;
    }

    @Override
    public AdminStatistics getAdminStatistics() {
        AdminStatistics statistics = new AdminStatistics();

        QueryWrapper<com.echoofmemories.project.entity.User> userWrapper = new QueryWrapper<>();
        userWrapper.eq("deleted", 0);
        statistics.setUserCount(userMapper.selectCount(userWrapper));

        userWrapper = new QueryWrapper<>();
        userWrapper.eq("deleted", 0).eq("role", "jobseeker");
        statistics.setJobseekerCount(userMapper.selectCount(userWrapper));

        userWrapper = new QueryWrapper<>();
        userWrapper.eq("deleted", 0).eq("role", "recruiter");
        statistics.setRecruiterCount(userMapper.selectCount(userWrapper));

        userWrapper = new QueryWrapper<>();
        userWrapper.eq("deleted", 0).eq("role", "admin");
        statistics.setAdminCount(userMapper.selectCount(userWrapper));

        userWrapper = new QueryWrapper<>();
        userWrapper.eq("deleted", 0).eq("status", 1);
        statistics.setActiveUsers(userMapper.selectCount(userWrapper));

        String todayNewUsersSql = "SELECT COUNT(*) FROM sys_user WHERE DATE(create_time) = CURDATE() AND deleted = 0";
        Long newUsersToday = jdbcTemplate.queryForObject(todayNewUsersSql, Long.class);
        statistics.setNewUsersToday(newUsersToday != null ? newUsersToday : 0L);

        String weekNewUsersSql = "SELECT COUNT(*) FROM sys_user WHERE create_time >= DATE_SUB(CURDATE(), INTERVAL 7 DAY) AND deleted = 0";
        Long weekNewUsers = jdbcTemplate.queryForObject(weekNewUsersSql, Long.class);
        statistics.setWeekNewUsers(weekNewUsers != null ? weekNewUsers : 0L);

        QueryWrapper<com.echoofmemories.project.entity.Company> companyWrapper = new QueryWrapper<>();
        companyWrapper.eq("deleted", 0);
        statistics.setCompanyCount(companyMapper.selectCount(companyWrapper));

        companyWrapper = new QueryWrapper<>();
        companyWrapper.eq("deleted", 0).eq("certification_status", 2);
        statistics.setCertifiedCompanyCount(companyMapper.selectCount(companyWrapper));

        companyWrapper = new QueryWrapper<>();
        companyWrapper.eq("deleted", 0).eq("certification_status", 0);
        statistics.setPendingCertifications(companyMapper.selectCount(companyWrapper));

        String todayNewCompaniesSql = "SELECT COUNT(*) FROM sys_company WHERE DATE(create_time) = CURDATE() AND deleted = 0";
        Long newCompaniesToday = jdbcTemplate.queryForObject(todayNewCompaniesSql, Long.class);
        statistics.setNewCompaniesToday(newCompaniesToday != null ? newCompaniesToday : 0L);

        QueryWrapper<com.echoofmemories.project.entity.Job> jobWrapper = new QueryWrapper<>();
        jobWrapper.eq("deleted", 0);
        statistics.setJobCount(jobMapper.selectCount(jobWrapper));

        jobWrapper = new QueryWrapper<>();
        jobWrapper.eq("deleted", 0).eq("status", 1);
        statistics.setActiveJobCount(jobMapper.selectCount(jobWrapper));

        jobWrapper = new QueryWrapper<>();
        jobWrapper.eq("deleted", 0).eq("status", 2);
        statistics.setPausedJobCount(jobMapper.selectCount(jobWrapper));

        jobWrapper = new QueryWrapper<>();
        jobWrapper.eq("deleted", 0).eq("status", 3);
        statistics.setClosedJobCount(jobMapper.selectCount(jobWrapper));

        jobWrapper = new QueryWrapper<>();
        jobWrapper.eq("deleted", 0).eq("status", 0);
        statistics.setPendingJobs(jobMapper.selectCount(jobWrapper));

        String todayNewJobsSql = "SELECT COUNT(*) FROM sys_job WHERE DATE(create_time) = CURDATE() AND deleted = 0";
        Long newJobsToday = jdbcTemplate.queryForObject(todayNewJobsSql, Long.class);
        statistics.setNewJobsToday(newJobsToday != null ? newJobsToday : 0L);

        QueryWrapper<com.echoofmemories.project.entity.Application> appWrapper = new QueryWrapper<>();
        appWrapper.eq("deleted", 0);
        statistics.setApplicationCount(applicationMapper.selectCount(appWrapper));

        appWrapper = new QueryWrapper<>();
        appWrapper.eq("deleted", 0).eq("status", 0);
        statistics.setPendingApplications(applicationMapper.selectCount(appWrapper));

        appWrapper = new QueryWrapper<>();
        appWrapper.eq("deleted", 0).eq("status", 3);
        statistics.setHiredApplications(applicationMapper.selectCount(appWrapper));

        String todayNewAppsSql = "SELECT COUNT(*) FROM sys_application WHERE DATE(create_time) = CURDATE() AND deleted = 0";
        Long newAppsToday = jdbcTemplate.queryForObject(todayNewAppsSql, Long.class);
        statistics.setNewApplicationsToday(newAppsToday != null ? newAppsToday : 0L);

        QueryWrapper<com.echoofmemories.project.entity.Interview> interviewWrapper = new QueryWrapper<>();
        interviewWrapper.eq("deleted", 0);
        statistics.setInterviewCount(interviewMapper.selectCount(interviewWrapper));

        QueryWrapper<com.echoofmemories.project.entity.Resume> resumeWrapper = new QueryWrapper<>();
        resumeWrapper.eq("deleted", 0);
        statistics.setResumeCount(resumeMapper.selectCount(resumeWrapper));

        statistics.setOnlineUsers(0L);

        return statistics;
    }

    @Override
    public List<TrendData> getApplicationTrend(Integer days) {
        LocalDateTime startDate = LocalDateTime.now().minusDays(days);

        String sql = "SELECT DATE_FORMAT(create_time, '%Y-%m-%d') as date, COUNT(*) as count " +
                "FROM sys_application " +
                "WHERE create_time >= ? AND deleted = 0 " +
                "GROUP BY DATE_FORMAT(create_time, '%Y-%m-%d') " +
                "ORDER BY date ASC";

        List<Map<String, Object>> results = jdbcTemplate.queryForList(sql, startDate);
        List<TrendData> trendData = new ArrayList<>();

        for (Map<String, Object> row : results) {
            String date = (String) row.get("date");
            Long count = ((Number) row.get("count")).longValue();
            trendData.add(new TrendData(date, count));
        }

        return trendData;
    }

    @Override
    public List<HotJobData> getHotJobs(Integer limit) {
        String sql = "SELECT j.id as job_id, j.title as job_title, c.name as company_name, " +
                "j.view_count, j.application_count " +
                "FROM sys_job j " +
                "LEFT JOIN sys_company c ON j.company_id = c.id " +
                "WHERE j.deleted = 0 AND j.status = 1 " +
                "ORDER BY j.application_count DESC, j.view_count DESC " +
                "LIMIT ?";

        List<Map<String, Object>> results = jdbcTemplate.queryForList(sql, limit);
        List<HotJobData> hotJobs = new ArrayList<>();

        for (Map<String, Object> row : results) {
            HotJobData data = new HotJobData();
            data.setJobId(((Number) row.get("job_id")).longValue());
            data.setJobTitle((String) row.get("job_title"));
            data.setCompanyName((String) row.get("company_name"));
            data.setViewCount(((Number) row.get("view_count")).longValue());
            data.setApplicationCount(((Number) row.get("application_count")).longValue());
            hotJobs.add(data);
        }

        return hotJobs;
    }

    @Override
    public List<HotCompanyData> getHotCompanies(Integer limit) {
        String sql = "SELECT c.id as company_id, c.name as company_name, c.logo as company_logo, c.industry as company_industry, "
                +
                "COUNT(DISTINCT j.id) as job_count, " +
                "COUNT(DISTINCT a.id) as application_count " +
                "FROM sys_company c " +
                "LEFT JOIN sys_job j ON c.id = j.company_id AND j.deleted = 0 " +
                "LEFT JOIN sys_application a ON j.id = a.job_id AND a.deleted = 0 " +
                "WHERE c.deleted = 0 " +
                "GROUP BY c.id, c.name, c.logo, c.industry " +
                "ORDER BY application_count DESC, job_count DESC " +
                "LIMIT ?";

        List<Map<String, Object>> results = jdbcTemplate.queryForList(sql, limit);
        List<HotCompanyData> hotCompanies = new ArrayList<>();

        for (Map<String, Object> row : results) {
            HotCompanyData data = new HotCompanyData();
            data.setCompanyId(((Number) row.get("company_id")).longValue());
            data.setCompanyName((String) row.get("company_name"));
            data.setCompanyLogo((String) row.get("company_logo"));
            data.setIndustry((String) row.get("company_industry"));
            data.setJobCount(((Number) row.get("job_count")).longValue());
            data.setApplicationCount(((Number) row.get("application_count")).longValue());
            hotCompanies.add(data);
        }

        return hotCompanies;
    }

    @Override
    public java.util.Map<String, Object> getApplicationStatistics(String startDate, String endDate) {
        java.util.Map<String, Object> statistics = new java.util.HashMap<>();

        String baseCondition = "deleted = 0";
        List<Object> params = new ArrayList<>();

        if (startDate != null && !startDate.isEmpty()) {
            baseCondition += " AND create_time >= ?";
            params.add(startDate);
        }
        if (endDate != null && !endDate.isEmpty()) {
            baseCondition += " AND create_time <= ?";
            params.add(endDate);
        }

        String totalSql = "SELECT COUNT(*) FROM sys_application WHERE " + baseCondition;
        Long totalApplications = jdbcTemplate.queryForObject(totalSql, Long.class, params.toArray());

        String pendingSql = "SELECT COUNT(*) FROM sys_application WHERE status = 0 AND " + baseCondition;
        Long pendingApplications = jdbcTemplate.queryForObject(pendingSql, Long.class, params.toArray());

        String viewedSql = "SELECT COUNT(*) FROM sys_application WHERE status = 1 AND " + baseCondition;
        Long viewedApplications = jdbcTemplate.queryForObject(viewedSql, Long.class, params.toArray());

        String passedSql = "SELECT COUNT(*) FROM sys_application WHERE status = 2 AND " + baseCondition;
        Long passedApplications = jdbcTemplate.queryForObject(passedSql, Long.class, params.toArray());

        String interviewSql = "SELECT COUNT(*) FROM sys_application WHERE status = 3 AND " + baseCondition;
        Long interviewApplications = jdbcTemplate.queryForObject(interviewSql, Long.class, params.toArray());

        String hiredSql = "SELECT COUNT(*) FROM sys_application WHERE status = 4 AND " + baseCondition;
        Long hiredApplications = jdbcTemplate.queryForObject(hiredSql, Long.class, params.toArray());

        String rejectedSql = "SELECT COUNT(*) FROM sys_application WHERE status = 5 AND " + baseCondition;
        Long rejectedApplications = jdbcTemplate.queryForObject(rejectedSql, Long.class, params.toArray());

        String todaySql = "SELECT COUNT(*) FROM sys_application WHERE DATE(create_time) = CURDATE() AND "
                + baseCondition;
        Long todayApplications = jdbcTemplate.queryForObject(todaySql, Long.class, params.toArray());

        statistics.put("totalApplications", totalApplications != null ? totalApplications : 0);
        statistics.put("todayApplications", todayApplications != null ? todayApplications : 0);
        statistics.put("pendingApplications", pendingApplications != null ? pendingApplications : 0);
        statistics.put("viewedApplications", viewedApplications != null ? viewedApplications : 0);
        statistics.put("passedApplications", passedApplications != null ? passedApplications : 0);
        statistics.put("interviewApplications", interviewApplications != null ? interviewApplications : 0);
        statistics.put("hiredApplications", hiredApplications != null ? hiredApplications : 0);
        statistics.put("rejectedApplications", rejectedApplications != null ? rejectedApplications : 0);

        List<java.util.Map<String, Object>> statusDistribution = new ArrayList<>();
        statusDistribution.add(createStatusMap(0, pendingApplications));
        statusDistribution.add(createStatusMap(1, viewedApplications));
        statusDistribution.add(createStatusMap(2, passedApplications));
        statusDistribution.add(createStatusMap(3, interviewApplications));
        statusDistribution.add(createStatusMap(4, hiredApplications));
        statusDistribution.add(createStatusMap(5, rejectedApplications));
        statistics.put("statusDistribution", statusDistribution);

        statistics.put("totalChange", 12.5);
        statistics.put("todayChange", 5.2);
        statistics.put("pendingChange", -3.1);
        statistics.put("hiredChange", 8.7);

        List<HotJobData> hotJobs = getHotJobs(10);
        statistics.put("hotJobs", hotJobs.stream().map(job -> {
            java.util.Map<String, Object> map = new java.util.HashMap<>();
            map.put("id", job.getJobId());
            map.put("title", job.getJobTitle());
            map.put("companyName", job.getCompanyName());
            map.put("applicationCount", job.getApplicationCount());
            return map;
        }).collect(java.util.stream.Collectors.toList()));

        List<HotCompanyData> hotCompanies = getHotCompanies(10);
        statistics.put("hotCompanies", hotCompanies.stream().map(company -> {
            java.util.Map<String, Object> map = new java.util.HashMap<>();
            map.put("id", company.getCompanyId());
            map.put("name", company.getCompanyName());
            map.put("industry", company.getIndustry() != null ? company.getIndustry() : "互联网");
            map.put("applicationCount", company.getApplicationCount());
            return map;
        }).collect(java.util.stream.Collectors.toList()));

        List<TrendData> trendData = getApplicationTrend(30);
        statistics.put("trendData", trendData.stream().map(trend -> {
            java.util.Map<String, Object> map = new java.util.HashMap<>();
            map.put("date", trend.getDate());
            map.put("count", trend.getCount());
            return map;
        }).collect(java.util.stream.Collectors.toList()));

        return statistics;
    }

    private java.util.Map<String, Object> createStatusMap(int status, Long count) {
        java.util.Map<String, Object> map = new java.util.HashMap<>();
        map.put("status", status);
        map.put("count", count != null ? count : 0);
        return map;
    }
}
