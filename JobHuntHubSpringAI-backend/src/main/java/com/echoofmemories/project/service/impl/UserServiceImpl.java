package com.echoofmemories.project.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.echoofmemories.project.common.Constants;
import com.echoofmemories.project.dto.PageRequest;
import com.echoofmemories.project.entity.Company;
import com.echoofmemories.project.entity.User;
import com.echoofmemories.project.exception.CustomException;
import com.echoofmemories.project.mapper.UserMapper;
import com.echoofmemories.project.service.CompanyService;
import com.echoofmemories.project.service.RedisService;
import com.echoofmemories.project.service.UserService;
import com.echoofmemories.project.utils.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

/**
 * 用户服务实现类
 *
 * @author Echo of Memories
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    // Redis缓存相关常量
    private static final String USER_DETAIL_CACHE_KEY = "user:detail:";
    private static final String USER_USERNAME_CACHE_KEY = "user:username:";
    private static final String USER_EMAIL_CACHE_KEY = "user:email:";
    private static final long USER_CACHE_TTL = 30; // 30分钟

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final RedisService redisService;

    @Autowired
    private CompanyService companyService;

    @Override
    public User login(String username, String password) {
        if (StrUtil.isBlank(username) || StrUtil.isBlank(password)) {
            throw new CustomException("用户名和密码不能为空");
        }

        User user = userMapper.selectByUsername(username);
        if (user == null) {
            throw new CustomException("用户不存在");
        }

        if (user.getStatus() == 0) {
            throw new CustomException("账户已被禁用");
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new CustomException("密码错误");
        }

        // 生成JWT token
        String token = JwtUtils.generateToken(user.getId().toString(), user.getUsername());
        user.setToken(token);
        user.setPassword(null); // 清除密码字段

        return user;
    }

    @Override
    public User register(User user) {
        if (StrUtil.isBlank(user.getUsername()) || StrUtil.isBlank(user.getPassword())) {
            throw new CustomException("用户名和密码不能为空");
        }

        // 检查用户名是否已存在
        if (userMapper.selectByUsername(user.getUsername()) != null) {
            throw new CustomException("用户名已存在");
        }

        // 检查邮箱是否已存在
        if (StrUtil.isNotBlank(user.getEmail()) && userMapper.selectByEmail(user.getEmail()) != null) {
            throw new CustomException("邮箱已存在");
        }

        // 设置默认值
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        String role = user.getRole();
        if (!Constants.ROLE_JOBSEEKER.equals(role) && !Constants.ROLE_RECRUITER.equals(role)) {
            role = Constants.ROLE_JOBSEEKER;
        }
        user.setRole(role);
        user.setStatus(1);
        user.setAvatar(Constants.DEFAULT_AVATAR);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        user.setDeleted(0);

        if (userMapper.insert(user) > 0) {
            user.setPassword(null); // 清除密码字段
            return user;
        } else {
            throw new CustomException("注册失败");
        }
    }

    @Override
    public User getByUsername(String username) {
        // 1. 先查缓存
        String cacheKey = USER_USERNAME_CACHE_KEY + username;
        User user = redisService.get(cacheKey, User.class);

        if (user != null) {
            log.debug("User cache hit by username: {}", cacheKey);
            return user;
        }

        // 2. 缓存未命中，查数据库
        user = userMapper.selectByUsername(username);

        // 3. 写入缓存
        if (user != null) {
            redisService.set(cacheKey, user, USER_CACHE_TTL, TimeUnit.MINUTES);
            log.debug("User cached by username: {}", cacheKey);

            // 同时写入ID缓存
            String idCacheKey = USER_DETAIL_CACHE_KEY + user.getId();
            redisService.set(idCacheKey, user, USER_CACHE_TTL, TimeUnit.MINUTES);
        }

        return user;
    }

    @Override
    public User getByEmail(String email) {
        // 1. 先查缓存
        String cacheKey = USER_EMAIL_CACHE_KEY + email;
        User user = redisService.get(cacheKey, User.class);

        if (user != null) {
            log.debug("User cache hit by email: {}", cacheKey);
            return user;
        }

        // 2. 缓存未命中，查数据库
        user = userMapper.selectByEmail(email);

        // 3. 写入缓存
        if (user != null) {
            redisService.set(cacheKey, user, USER_CACHE_TTL, TimeUnit.MINUTES);
            log.debug("User cached by email: {}", cacheKey);

            // 同时写入ID缓存
            String idCacheKey = USER_DETAIL_CACHE_KEY + user.getId();
            redisService.set(idCacheKey, user, USER_CACHE_TTL, TimeUnit.MINUTES);
        }

        return user;
    }

    @Override
    public Page<User> getUserPage(PageRequest pageRequest) {
        Page<User> page = new Page<>(pageRequest.getPageNum(), pageRequest.getPageSize());

        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("deleted", 0);

        if (StrUtil.isNotBlank(pageRequest.getKeyword())) {
            queryWrapper.and(wrapper -> wrapper
                    .like("username", pageRequest.getKeyword())
                    .or()
                    .like("nickname", pageRequest.getKeyword())
                    .or()
                    .like("email", pageRequest.getKeyword()));
        }

        if (StrUtil.isNotBlank(pageRequest.getRole())) {
            queryWrapper.eq("role", pageRequest.getRole());
        }

        if (pageRequest.getStatus() != null) {
            queryWrapper.eq("status", pageRequest.getStatus());
        }

        queryWrapper.orderByDesc("create_time");
        Page<User> pageInfo = this.page(page, queryWrapper);
        pageInfo.getRecords().forEach(user -> {
            Company company = companyService.getById(user.getCompanyId());
            if (company != null) {
                user.setCompanyName(company.getName());
            }
        });
        return  pageInfo;
    }

    @Override
    public boolean updatePassword(Long userId, String oldPassword, String newPassword) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new CustomException("用户不存在");
        }

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new CustomException("原密码错误");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdateTime(LocalDateTime.now());

        boolean result = userMapper.updateById(user) > 0;

        // 更新成功后，删除相关缓存
        if (result) {
            // 删除用户详情缓存
            String idCacheKey = USER_DETAIL_CACHE_KEY + userId;
            redisService.delete(idCacheKey);
            log.debug("Deleted user detail cache: {}", idCacheKey);

            // 删除用户名缓存
            if (user.getUsername() != null) {
                String usernameCacheKey = USER_USERNAME_CACHE_KEY + user.getUsername();
                redisService.delete(usernameCacheKey);
                log.debug("Deleted username cache: {}", usernameCacheKey);
            }

            // 删除邮箱缓存
            if (user.getEmail() != null) {
                String emailCacheKey = USER_EMAIL_CACHE_KEY + user.getEmail();
                redisService.delete(emailCacheKey);
                log.debug("Deleted email cache: {}", emailCacheKey);
            }
        }

        return result;
    }

    @Override
    public boolean resetPassword(Long userId, String newPassword) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new CustomException("用户不存在");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdateTime(LocalDateTime.now());

        boolean result = userMapper.updateById(user) > 0;

        // 更新成功后，删除相关缓存
        if (result) {
            // 删除用户详情缓存
            String idCacheKey = USER_DETAIL_CACHE_KEY + userId;
            redisService.delete(idCacheKey);
            log.debug("Deleted user detail cache: {}", idCacheKey);

            // 删除用户名缓存
            if (user.getUsername() != null) {
                String usernameCacheKey = USER_USERNAME_CACHE_KEY + user.getUsername();
                redisService.delete(usernameCacheKey);
                log.debug("Deleted username cache: {}", usernameCacheKey);
            }

            // 删除邮箱缓存
            if (user.getEmail() != null) {
                String emailCacheKey = USER_EMAIL_CACHE_KEY + user.getEmail();
                redisService.delete(emailCacheKey);
                log.debug("Deleted email cache: {}", emailCacheKey);
            }
        }

        return result;
    }

    @Override
    public boolean updateStatus(Long userId, Integer status) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new CustomException("用户不存在");
        }

        user.setStatus(status);
        user.setUpdateTime(LocalDateTime.now());

        boolean result = userMapper.updateById(user) > 0;

        // 更新成功后，删除相关缓存
        if (result) {
            // 删除用户详情缓存
            String idCacheKey = USER_DETAIL_CACHE_KEY + userId;
            redisService.delete(idCacheKey);
            log.debug("Deleted user detail cache: {}", idCacheKey);

            // 删除用户名缓存
            if (user.getUsername() != null) {
                String usernameCacheKey = USER_USERNAME_CACHE_KEY + user.getUsername();
                redisService.delete(usernameCacheKey);
                log.debug("Deleted username cache: {}", usernameCacheKey);
            }

            // 删除邮箱缓存
            if (user.getEmail() != null) {
                String emailCacheKey = USER_EMAIL_CACHE_KEY + user.getEmail();
                redisService.delete(emailCacheKey);
                log.debug("Deleted email cache: {}", emailCacheKey);
            }
        }

        return result;
    }


    @Override
    public Page<User> getUserPageWithFilter(PageRequest pageRequest, String role, String keyword) {
        Page<User> page = new Page<>(pageRequest.getPageNum(), pageRequest.getPageSize());
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("deleted", 0);
        if (StrUtil.isNotBlank(keyword)) {
            queryWrapper.and(wrapper -> wrapper.like("username", keyword).or().like("email", keyword));
        }
        if (StrUtil.isNotBlank(role)) {
            queryWrapper.eq("role", role);
        }
        queryWrapper.orderByDesc("create_time");
        Page<User> pageInfo = this.page(page, queryWrapper);

        pageInfo.getRecords().forEach(user -> {
            Company company = companyService.getById(user.getCompanyId());
            if (company != null) {
                user.setCompanyName(company.getName());
            }
        });
        return  pageInfo;
    }

    @Override
    public boolean updateRole(Long userId, String role) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new CustomException("用户不存在");
        }
        user.setRole(role);
        user.setUpdateTime(LocalDateTime.now());
        boolean result = userMapper.updateById(user) > 0;
        if (result) {
            String idCacheKey = USER_DETAIL_CACHE_KEY + userId;
            redisService.delete(idCacheKey);
            if (user.getUsername() != null) {
                String usernameCacheKey = USER_USERNAME_CACHE_KEY + user.getUsername();
                redisService.delete(usernameCacheKey);
            }
        }
        return result;
    }

    @Override
    public java.util.Map<String, Object> getUserStatistics(Long userId) {
        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        User user = userMapper.selectById(userId);
        if (user == null) {
            return stats;
        }
        stats.put("applicationCount", 0);
        stats.put("interviewCount", 0);
        stats.put("favoriteCount", 0);
        stats.put("resumeCount", 0);
        stats.put("companyCount", 0);
        stats.put("jobCount", 0);
        stats.put("receivedApplicationCount", 0);
        return stats;
    }

}

