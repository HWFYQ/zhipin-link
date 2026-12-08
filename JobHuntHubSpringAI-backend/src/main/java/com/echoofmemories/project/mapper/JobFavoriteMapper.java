package com.echoofmemories.project.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.echoofmemories.project.entity.JobFavorite;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface JobFavoriteMapper extends BaseMapper<JobFavorite> {

    IPage<JobFavorite> selectFavoritesByUserId(Page<JobFavorite> page, @Param("userId") Long userId);

    int checkFavoriteExists(@Param("userId") Long userId, @Param("jobId") Long jobId);

    JobFavorite selectFavoriteByUserAndJob(@Param("userId") Long userId, @Param("jobId") Long jobId);
}
