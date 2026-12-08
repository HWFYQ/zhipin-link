package com.echoofmemories.project.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.echoofmemories.project.entity.Interview;

public interface InterviewService extends IService<Interview> {

    boolean createInterview(Interview interview, Long userId);

    boolean updateInterview(Interview interview, Long userId);

    boolean confirmInterview(Long id, Long userId);

    boolean cancelInterview(Long id, String cancelReason, Long userId);

    IPage<Interview> getInterviewsByJobseeker(Integer page, Integer pageSize, Long userId, Integer status);

    IPage<Interview> getInterviewsByRecruiter(Integer page, Integer pageSize, Long userId, Integer status, String keyword);

    IPage<Interview> getAllInterviews(Integer page, Integer pageSize, Integer status);

    Interview getInterviewWithDetails(Long id, Long userId);

    boolean updateInterviewStatus(Long id, Integer status, Long userId);
}
