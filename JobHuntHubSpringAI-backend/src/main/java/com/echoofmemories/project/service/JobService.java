package com.echoofmemories.project.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.echoofmemories.project.entity.Job;

public interface JobService extends IService<Job> {

    IPage<Job> getJobPage(Integer page, Integer pageSize, String title, String location,
            Integer salaryMin, Integer salaryMax, String companyName,
            String jobType, String education, String experience, Integer status);

    IPage<Job> getMyJobPage(Integer page, Integer pageSize, String title, Integer status, Long userId);

    Job getJobWithDetails(Long id);

    boolean createJob(Job job, Long userId);

    boolean updateJob(Job job, Long userId);

    boolean deleteJob(Long id, Long userId);

    boolean updateJobStatus(Long id, Integer status, Long userId);

    IPage<Job> getHotJobs(Integer page, Integer pageSize, String orderBy);

    boolean incrementViewCount(Long id);
}
