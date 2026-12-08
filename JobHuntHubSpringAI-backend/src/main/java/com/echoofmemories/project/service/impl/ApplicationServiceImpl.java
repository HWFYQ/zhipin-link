package com.echoofmemories.project.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.echoofmemories.project.entity.Application;
import com.echoofmemories.project.entity.Job;
import com.echoofmemories.project.entity.User;
import com.echoofmemories.project.exception.CustomException;
import com.echoofmemories.project.mapper.ApplicationMapper;
import com.echoofmemories.project.mapper.JobMapper;
import com.echoofmemories.project.mapper.UserMapper;
import com.echoofmemories.project.service.ApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ApplicationServiceImpl extends ServiceImpl<ApplicationMapper, Application> implements ApplicationService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JobMapper jobMapper;

    @Override
    public boolean applyJob(Long jobId, Long resumeId, Long userId) {
        int count = baseMapper.checkDuplicateApplication(userId, jobId);
        if (count > 0) {
            throw new CustomException("您已投递过该职位，请勿重复投递");
        }

        Job job = jobMapper.selectById(jobId);
        if (job == null || job.getDeleted() == 1) {
            throw new CustomException("职位不存在或已关闭");
        }

        Application application = new Application();
        application.setUserId(userId);
        application.setJobId(jobId);
        application.setResumeId(resumeId);
        application.setStatus(0);
        application.setStatusUpdateTime(LocalDateTime.now());

        boolean success = save(application);
        if (success) {
            job.setApplicationCount(job.getApplicationCount() + 1);
            jobMapper.updateById(job);
        }

        return success;
    }

    @Override
    public boolean withdrawApplication(Long id, Long userId) {
        Application application = getById(id);
        if (application == null) {
            throw new CustomException("投递记录不存在");
        }

        if (!application.getUserId().equals(userId)) {
            throw new CustomException("无权限撤回此投递");
        }

        if (application.getStatus() != 0) {
            throw new CustomException("只有待查看状态的投递可以撤回");
        }

        return removeById(id);
    }

    @Override
    public IPage<Application> getMyApplications(Integer page, Integer pageSize, Long userId, Integer status, Long jobId) {
        Page<Application> pageParam = new Page<>(page, pageSize);
        return baseMapper.selectMyApplications(pageParam, userId, status, jobId);
    }

    @Override
    public IPage<Application> getReceivedApplications(Integer page, Integer pageSize, Long userId, Integer status) {
        Page<Application> pageParam = new Page<>(page, pageSize);
        return baseMapper.selectReceivedApplications(pageParam, userId, status);
    }

    @Override
    public IPage<Application> getAllApplications(Integer page, Integer pageSize, Integer status) {
        Page<Application> pageParam = new Page<>(page, pageSize);
        return baseMapper.selectAllApplications(pageParam, status);
    }

    @Override
    public Application getApplicationWithDetails(Long id, Long userId) {
        Application application = baseMapper.selectApplicationWithDetails(id);
        if (application == null) {
            throw new CustomException("投递记录不存在");
        }

        User user = userMapper.selectById(userId);
        if (!"admin".equals(user.getRole())) {
            Job job = jobMapper.selectById(application.getJobId());
            if (!application.getUserId().equals(userId) && !job.getUserId().equals(userId)) {
                throw new CustomException("无权限查看此投递记录");
            }
        }

        return application;
    }

    @Override
    public boolean updateApplicationStatus(Long id, Integer status, Long userId) {
        Application application = getById(id);
        if (application == null) {
            throw new CustomException("投递记录不存在");
        }

        Job job = jobMapper.selectById(application.getJobId());
        User user = userMapper.selectById(userId);

        if (!"admin".equals(user.getRole()) && !job.getUserId().equals(userId)) {
            throw new CustomException("无权限修改此投递状态");
        }

        application.setStatus(status);
        application.setStatusUpdateTime(LocalDateTime.now());
        return updateById(application);
    }
}
