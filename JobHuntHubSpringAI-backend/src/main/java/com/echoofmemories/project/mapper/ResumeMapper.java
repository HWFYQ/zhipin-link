package com.echoofmemories.project.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.echoofmemories.project.entity.Resume;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ResumeMapper extends BaseMapper<Resume> {

    List<Resume> selectResumesByUserId(@Param("userId") Long userId);

    Resume selectDefaultResume(@Param("userId") Long userId);

    int clearDefaultResume(@Param("userId") Long userId);
}
