package com.echoofmemories.project.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.echoofmemories.project.entity.Job;
import com.echoofmemories.project.entity.JobFavorite;
import com.echoofmemories.project.exception.CustomException;
import com.echoofmemories.project.mapper.JobFavoriteMapper;
import com.echoofmemories.project.mapper.JobMapper;
import com.echoofmemories.project.service.JobFavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

@Service
public class JobFavoriteServiceImpl extends ServiceImpl<JobFavoriteMapper, JobFavorite> implements JobFavoriteService {

    @Autowired
    private JobMapper jobMapper;

    @Override
    public boolean addFavorite(Long jobId, Long userId) {
        Job job = jobMapper.selectById(jobId);
        if (job == null || job.getDeleted() == 1) {
            throw new CustomException("职位不存在或已关闭");
        }

        JobFavorite existing = lambdaQuery()
                .eq(JobFavorite::getUserId, userId)
                .eq(JobFavorite::getJobId, jobId)
                .one();

        if (existing != null) {
            if (existing.getDeleted() != null && existing.getDeleted() == 1) {
                existing.setDeleted(0);
                try {
                    return updateById(existing);
                } catch (DuplicateKeyException e) {
                    return true;
                }
            }
            return true;
        }

        JobFavorite favorite = new JobFavorite();
        favorite.setUserId(userId);
        favorite.setJobId(jobId);
        favorite.setDeleted(0);

        try {
            return save(favorite);
        } catch (DuplicateKeyException e) {
            return true;
        }
    }

    @Override
    public boolean removeFavorite(Long jobId, Long userId) {
        JobFavorite favorite = baseMapper.selectFavoriteByUserAndJob(userId, jobId);
        if (favorite == null) {
            throw new CustomException("收藏记录不存在");
        }

        return removeById(favorite.getId());
    }

    @Override
    public IPage<JobFavorite> getFavoritesByUserId(Integer page, Integer pageSize, Long userId) {
        Page<JobFavorite> pageParam = new Page<>(page, pageSize);
        return baseMapper.selectFavoritesByUserId(pageParam, userId);
    }

    @Override
    public boolean checkFavoriteExists(Long jobId, Long userId) {
        int count = baseMapper.checkFavoriteExists(userId, jobId);
        return count > 0;
    }
}
