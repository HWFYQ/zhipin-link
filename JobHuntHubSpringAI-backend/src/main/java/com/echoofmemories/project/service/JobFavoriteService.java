package com.echoofmemories.project.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.echoofmemories.project.entity.JobFavorite;

public interface JobFavoriteService extends IService<JobFavorite> {

    boolean addFavorite(Long jobId, Long userId);

    boolean removeFavorite(Long jobId, Long userId);

    IPage<JobFavorite> getFavoritesByUserId(Integer page, Integer pageSize, Long userId);

    boolean checkFavoriteExists(Long jobId, Long userId);
}
