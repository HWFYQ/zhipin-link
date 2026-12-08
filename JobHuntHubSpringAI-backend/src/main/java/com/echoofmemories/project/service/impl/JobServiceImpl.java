package com.echoofmemories.project.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.echoofmemories.project.entity.Job;
import com.echoofmemories.project.entity.User;
import com.echoofmemories.project.exception.CustomException;
import com.echoofmemories.project.mapper.JobMapper;
import com.echoofmemories.project.mapper.UserMapper;
import com.echoofmemories.project.service.JobService;
import com.echoofmemories.project.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class JobServiceImpl extends ServiceImpl<JobMapper, Job> implements JobService {

    // Redis缓存相关常量
    private static final String JOB_DETAIL_CACHE_KEY = "job:detail:";
    private static final String JOB_HOT_LIST_CACHE_KEY = "job:hot:list:";
    private static final long JOB_DETAIL_CACHE_TTL = 30; // 30分钟
    private static final long JOB_HOT_LIST_CACHE_TTL = 10; // 10分钟

    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private RedisService redisService;

    @Override
    public IPage<Job> getJobPage(Integer page, Integer pageSize, String title, String location,
            Integer salaryMin, Integer salaryMax, String companyName,
            String jobType, String education, String experience, Integer status) {
        Page<Job> pageParam = new Page<>(page, pageSize);
        return baseMapper.selectJobPage(pageParam, title, location, salaryMin, salaryMax,
                companyName, jobType, education, experience, status);
    }

    @Override
    public IPage<Job> getMyJobPage(Integer page, Integer pageSize, String title, Integer status, Long userId) {
        Page<Job> pageParam = new Page<>(page, pageSize);
        QueryWrapper<Job> wrapper = new QueryWrapper<>();
        wrapper.eq("deleted", 0).eq("user_id", userId);
        if (StringUtils.hasText(title)) {
            wrapper.like("title", title);
        }
        if (status != null) {
            wrapper.eq("status", status);
        }
        wrapper.orderByDesc("create_time");
        return baseMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public Job getJobWithDetails(Long id) {
        // 1. 先查缓存
        String cacheKey = JOB_DETAIL_CACHE_KEY + id;
        Job job = redisService.get(cacheKey, Job.class);
        
        if (job != null) {
            log.debug("缓存命中: " + cacheKey);
            return job;
        }
        
        // 2. 缓存未命中，查数据库
        job = baseMapper.selectJobWithDetails(id);
        
        // 3. 写入缓存
        if (job != null) {
            redisService.set(cacheKey, job, JOB_DETAIL_CACHE_TTL, TimeUnit.MINUTES);
            log.debug("写入缓存: " + cacheKey);
        }
        
        return job;
    }

    @Override
    public boolean createJob(Job job, Long userId) {
        job.setUserId(userId);
        job.setStatus(1);
        job.setViewCount(0);
        job.setApplicationCount(0);
        return save(job);
    }

    @Override
    public boolean updateJob(Job job, Long userId) {
        Job existingJob = getById(job.getId());
        if (existingJob == null) {
            throw new CustomException("职位不存在");
        }

        User user = userMapper.selectById(userId);
        if (!"admin".equals(user.getRole()) && !existingJob.getUserId().equals(userId)) {
            throw new CustomException("无权限修改此职位");
        }
        
        boolean result = updateById(job);
        
        // 更新成功后，删除相关缓存
        if (result) {
            // 删除详情缓存
            String detailCacheKey = JOB_DETAIL_CACHE_KEY + job.getId();
            redisService.delete(detailCacheKey);
            log.debug("Deleted job detail cache: " + detailCacheKey);
            
            // 删除热门职位列表缓存（因为排序可能会变化）
            Set<String> hotJobKeys = redisService.keys(JOB_HOT_LIST_CACHE_KEY + "*");
            if (hotJobKeys != null && !hotJobKeys.isEmpty()) {
                redisService.delete(new ArrayList<>(hotJobKeys));
                log.debug("Deleted hot job list caches, count: " + hotJobKeys.size());
            }
        }
        
        return result;
    }

    @Override
    public boolean deleteJob(Long id, Long userId) {
        Job job = getById(id);
        if (job == null) {
            throw new CustomException("职位不存在");
        }

        User user = userMapper.selectById(userId);
        if (!"admin".equals(user.getRole()) && !job.getUserId().equals(userId)) {
            throw new CustomException("无权限删除此职位");
        }

        return removeById(id);
    }

    @Override
    public boolean updateJobStatus(Long id, Integer status, Long userId) {
        Job job = getById(id);
        if (job == null) {
            throw new CustomException("职位不存在");
        }

        User user = userMapper.selectById(userId);
        if (!"admin".equals(user.getRole()) && !job.getUserId().equals(userId)) {
            throw new CustomException("无权限修改职位状态");
        }

        job.setStatus(status);
        return updateById(job);
    }

    @Override
    public IPage<Job> getHotJobs(Integer page, Integer pageSize, String orderBy) {
        // 缓存key
        String cacheKey = JOB_HOT_LIST_CACHE_KEY + page + ":" + pageSize + ":" + orderBy;
        
        // 尝试从缓存获取
        IPage<Job> cachedPage = redisService.get(cacheKey, Page.class);
        if (cachedPage != null) {
            log.debug("Hot jobs cache hit: " + cacheKey);
            return cachedPage;
        }
        
        // 缓存未命中，查询数据库
        Page<Job> pageParam = new Page<>(page, pageSize);
        IPage<Job> result = baseMapper.selectHotJobs(pageParam, orderBy);
        
        // 写入缓存
        if (result != null && result.getRecords() != null && !result.getRecords().isEmpty()) {
            redisService.set(cacheKey, result, JOB_HOT_LIST_CACHE_TTL, TimeUnit.MINUTES);
            log.debug("Hot jobs cached: " + cacheKey);
        }
        
        return result;
    }

    @Override
    public boolean incrementViewCount(Long id) {
        Job job = getById(id);
        if (job != null) {
            job.setViewCount(job.getViewCount() + 1);
            return updateById(job);
        }
        return false;
    }
}
