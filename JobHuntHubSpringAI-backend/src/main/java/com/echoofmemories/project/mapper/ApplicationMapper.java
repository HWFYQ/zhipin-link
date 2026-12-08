package com.echoofmemories.project.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.echoofmemories.project.entity.Application;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ApplicationMapper extends BaseMapper<Application> {

    IPage<Application> selectMyApplications(Page<Application> page,
            @Param("userId") Long userId,
            @Param("status") Integer status,
            @Param("jobId") Long jobId);

    IPage<Application> selectReceivedApplications(Page<Application> page,
            @Param("recruiterId") Long recruiterId,
            @Param("status") Integer status);

    IPage<Application> selectAllApplications(Page<Application> page,
            @Param("status") Integer status);

    Application selectApplicationWithDetails(@Param("id") Long id);

    int checkDuplicateApplication(@Param("userId") Long userId, @Param("jobId") Long jobId);
}
