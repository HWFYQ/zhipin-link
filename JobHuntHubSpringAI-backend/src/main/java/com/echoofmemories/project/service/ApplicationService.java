package com.echoofmemories.project.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.echoofmemories.project.entity.Application;

public interface ApplicationService extends IService<Application> {

    boolean applyJob(Long jobId, Long resumeId, Long userId);

    boolean withdrawApplication(Long id, Long userId);

    IPage<Application> getMyApplications(Integer page, Integer pageSize, Long userId, Integer status, Long jobId);

    IPage<Application> getReceivedApplications(Integer page, Integer pageSize, Long userId, Integer status);

    IPage<Application> getAllApplications(Integer page, Integer pageSize, Integer status);

    Application getApplicationWithDetails(Long id, Long userId);

    boolean updateApplicationStatus(Long id, Integer status, Long userId);
}
