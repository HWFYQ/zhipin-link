package com.echoofmemories.project.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.echoofmemories.project.entity.Job;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface JobMapper extends BaseMapper<Job> {

    IPage<Job> selectJobPage(Page<Job> page,
            @Param("title") String title,
            @Param("location") String location,
            @Param("salaryMin") Integer salaryMin,
            @Param("salaryMax") Integer salaryMax,
            @Param("companyName") String companyName,
            @Param("jobType") String jobType,
            @Param("education") String education,
            @Param("experience") String experience,
            @Param("status") Integer status);

    Job selectJobWithDetails(@Param("id") Long id);

    IPage<Job> selectHotJobs(Page<Job> page, @Param("orderBy") String orderBy);

    List<Job> selectJobsWithCompany(@Param("status") Integer status, @Param("limit") Integer limit);
}
