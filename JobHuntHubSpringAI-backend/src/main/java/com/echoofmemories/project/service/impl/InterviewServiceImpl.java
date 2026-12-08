package com.echoofmemories.project.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.echoofmemories.project.entity.Application;
import com.echoofmemories.project.entity.Interview;
import com.echoofmemories.project.entity.User;
import com.echoofmemories.project.exception.CustomException;
import com.echoofmemories.project.mapper.ApplicationMapper;
import com.echoofmemories.project.mapper.InterviewMapper;
import com.echoofmemories.project.mapper.UserMapper;
import com.echoofmemories.project.service.InterviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class InterviewServiceImpl extends ServiceImpl<InterviewMapper, Interview> implements InterviewService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ApplicationMapper applicationMapper;

    @Override
    public boolean createInterview(Interview interview, Long userId) {
        Application application = applicationMapper.selectById(interview.getApplicationId());
        if (application == null) {
            throw new CustomException("投递记录不存在");
        }

        interview.setUserId(application.getUserId());
        interview.setRecruiterId(userId);
        interview.setJobId(application.getJobId());
        interview.setStatus(0);

        return save(interview);
    }

    @Override
    public boolean updateInterview(Interview interview, Long userId) {
        Interview existingInterview = getById(interview.getId());
        if (existingInterview == null) {
            throw new CustomException("面试记录不存在");
        }

        User user = userMapper.selectById(userId);
        if (!"admin".equals(user.getRole()) && !existingInterview.getRecruiterId().equals(userId)) {
            throw new CustomException("无权限修改此面试");
        }

        return updateById(interview);
    }

    @Override
    public boolean confirmInterview(Long id, Long userId) {
        Interview interview = getById(id);
        if (interview == null) {
            throw new CustomException("面试记录不存在");
        }

        if (!interview.getUserId().equals(userId)) {
            throw new CustomException("无权限确认此面试");
        }

        if (interview.getStatus() != 0) {
            throw new CustomException("只有待确认状态的面试可以确认");
        }

        interview.setStatus(1);
        return updateById(interview);
    }

    @Override
    public boolean cancelInterview(Long id, String cancelReason, Long userId) {
        Interview interview = getById(id);
        if (interview == null) {
            throw new CustomException("面试记录不存在");
        }

        User user = userMapper.selectById(userId);
        if (!"admin".equals(user.getRole()) &&
                !interview.getUserId().equals(userId) &&
                !interview.getRecruiterId().equals(userId)) {
            throw new CustomException("无权限取消此面试");
        }

        interview.setStatus(3);
        interview.setCancelReason(cancelReason);
        return updateById(interview);
    }

    @Override
    public IPage<Interview> getInterviewsByJobseeker(Integer page, Integer pageSize, Long userId, Integer status) {
        Page<Interview> pageParam = new Page<>(page, pageSize);
        return baseMapper.selectInterviewsByJobseeker(pageParam, userId, status);
    }

    @Override
    public IPage<Interview> getInterviewsByRecruiter(Integer page, Integer pageSize, Long userId, Integer status, String keyword) {
        Page<Interview> pageParam = new Page<>(page, pageSize);
        return baseMapper.selectInterviewsByRecruiter(pageParam, userId, status, keyword);
    }

    @Override
    public IPage<Interview> getAllInterviews(Integer page, Integer pageSize, Integer status) {
        Page<Interview> pageParam = new Page<>(page, pageSize);
        return baseMapper.selectAllInterviews(pageParam, status);
    }

    @Override
    public Interview getInterviewWithDetails(Long id, Long userId) {
        Interview interview = baseMapper.selectInterviewWithDetails(id);
        if (interview == null) {
            throw new CustomException("面试记录不存在");
        }

        User user = userMapper.selectById(userId);
        if (!"admin".equals(user.getRole()) &&
                !interview.getUserId().equals(userId) &&
                !interview.getRecruiterId().equals(userId)) {
            throw new CustomException("无权限查看此面试");
        }

        return interview;
    }

    @Override
    public boolean updateInterviewStatus(Long id, Integer status, Long userId) {
        Interview interview = getById(id);
        if (interview == null) {
            throw new CustomException("面试记录不存在");
        }

        User user = userMapper.selectById(userId);
        if (!"admin".equals(user.getRole()) && !interview.getRecruiterId().equals(userId)) {
            throw new CustomException("无权限修改面试状态");
        }

        interview.setStatus(status);
        return updateById(interview);
    }
}
