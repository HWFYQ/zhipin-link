package com.echoofmemories.project.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.echoofmemories.project.entity.Interview;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface InterviewMapper extends BaseMapper<Interview> {

    IPage<Interview> selectInterviewsByJobseeker(Page<Interview> page,
            @Param("userId") Long userId,
            @Param("status") Integer status);

    IPage<Interview> selectInterviewsByRecruiter(Page<Interview> page,
            @Param("recruiterId") Long recruiterId,
            @Param("status") Integer status,
            @Param("keyword") String keyword);

    IPage<Interview> selectAllInterviews(Page<Interview> page,
            @Param("status") Integer status);

    Interview selectInterviewWithDetails(@Param("id") Long id);
}
