package com.echoofmemories.project.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.echoofmemories.project.entity.Company;
import com.echoofmemories.project.entity.User;
import com.echoofmemories.project.exception.CustomException;
import com.echoofmemories.project.mapper.CompanyMapper;
import com.echoofmemories.project.mapper.UserMapper;
import com.echoofmemories.project.service.CompanyService;
import com.echoofmemories.project.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class CompanyServiceImpl extends ServiceImpl<CompanyMapper, Company> implements CompanyService {

    // Redis缓存相关常量
    private static final String COMPANY_DETAIL_CACHE_KEY = "company:detail:";
    private static final String COMPANY_LIST_CACHE_KEY = "company:list:";
    private static final long COMPANY_DETAIL_CACHE_TTL = 30; // 30分钟
    private static final long COMPANY_LIST_CACHE_TTL = 15; // 15分钟

    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private RedisService redisService;

    @Override
    public IPage<Company> getCompanyPage(Integer page, Integer pageSize, String name, String industry,
            Integer certificationStatus) {
        // 缓存key
        String cacheKey = COMPANY_LIST_CACHE_KEY + page + ":" + pageSize + ":" + 
                (name == null ? "" : name) + ":" + 
                (industry == null ? "" : industry) + ":" + 
                (certificationStatus == null ? "" : certificationStatus);
        
        // 尝试从缓存获取
        IPage<Company> cachedPage = redisService.get(cacheKey, Page.class);
        if (cachedPage != null) {
            log.debug("Company list cache hit: {}", cacheKey);
            return cachedPage;
        }
        
        // 缓存未命中，查询数据库
        Page<Company> pageParam = new Page<>(page, pageSize);
        IPage<Company> result = baseMapper.selectCompanyPage(pageParam, name, industry, certificationStatus);
        
        // 写入缓存
        if (result != null && result.getRecords() != null && !result.getRecords().isEmpty()) {
            redisService.set(cacheKey, result, COMPANY_LIST_CACHE_TTL, TimeUnit.MINUTES);
            log.debug("Company list cached: {}", cacheKey);
        }
        
        return result;
    }

    @Override
    public Company getCompanyWithCreator(Long id) {
        // 1. 先查缓存
        String cacheKey = COMPANY_DETAIL_CACHE_KEY + id;
        Company company = redisService.get(cacheKey, Company.class);
        
        if (company != null) {
            log.debug("Company cache hit: {}", cacheKey);
            return company;
        }
        
        // 2. 缓存未命中，查数据库
        company = baseMapper.selectCompanyWithCreator(id);
        
        // 3. 写入缓存
        if (company != null) {
            redisService.set(cacheKey, company, COMPANY_DETAIL_CACHE_TTL, TimeUnit.MINUTES);
            log.debug("Company cached: {}", cacheKey);
        }
        
        return company;
    }

    @Override
    public Company getMyCompany(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null || user.getCompanyId() == null) {
            return null;
        }
        return getById(user.getCompanyId());
    }

    @Override
    public boolean createCompany(Company company, Long userId) {
        company.setUserId(userId);
        company.setCertificationStatus(0);
        return save(company);
    }

    @Override
    public boolean updateCompany(Company company, Long userId) {
        Company existingCompany = getById(company.getId());
        if (existingCompany == null) {
            throw new CustomException("公司不存在");
        }

        User user = userMapper.selectById(userId);
        if (!"".equals(user.getRole()) && !existingCompany.getUserId().equals(userId)) {
            throw new CustomException("无权限修改此公司");
        }

        boolean result = updateById(company);
        
        // 更新成功后，删除相关缓存
        if (result) {
            // 删除详情缓存
            String detailCacheKey = COMPANY_DETAIL_CACHE_KEY + company.getId();
            redisService.delete(detailCacheKey);
            log.debug("Deleted company detail cache: {}", detailCacheKey);
            
            // 删除公司列表缓存（因为公司信息变化可能影响列表展示）
            Set<String> companyListKeys = redisService.keys(COMPANY_LIST_CACHE_KEY + "*");
            if (companyListKeys != null && !companyListKeys.isEmpty()) {
                redisService.delete(new ArrayList<>(companyListKeys));
                log.debug("Deleted company list caches, count: {}", companyListKeys.size());
            }
        }
        
        return result;
    }

    @Override
    public boolean deleteCompany(Long id, Long userId) {
        Company company = getById(id);
        if (company == null) {
            throw new CustomException("企业不存在");
        }

        User user = userMapper.selectById(userId);
        if (!"admin".equals(user.getRole()) && !company.getUserId().equals(userId)) {
            throw new CustomException("无权限删除此企业");
        }

        boolean result = removeById(id);
        
        // 删除成功后，清除缓存
        if (result) {
            // 删除详情缓存
            String detailCacheKey = COMPANY_DETAIL_CACHE_KEY + id;
            redisService.delete(detailCacheKey);
            log.debug("Deleted company detail cache: {}", detailCacheKey);
            
            // 删除公司列表缓存
            Set<String> companyListKeys = redisService.keys(COMPANY_LIST_CACHE_KEY + "*");
            if (companyListKeys != null && !companyListKeys.isEmpty()) {
                redisService.delete(new ArrayList<>(companyListKeys));
                log.debug("Deleted company list caches, count: {}", companyListKeys.size());
            }
        }
        
        return result;
    }

    @Override
    public boolean updateCertificationStatus(Long id, Integer status, Long userId) {
        User user = userMapper.selectById(userId);
        if (!"admin".equals(user.getRole())) {
            throw new CustomException("只有管理员可以更新认证状态");
        }

        Company company = getById(id);
        if (company == null) {
            throw new CustomException("企业不存在");
        }

        company.setCertificationStatus(status);
        return updateById(company);
    }
}
