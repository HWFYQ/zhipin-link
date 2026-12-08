package com.echoofmemories.project.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.echoofmemories.project.dto.PageRequest;
import com.echoofmemories.project.entity.User;

/**
 * 用户服务接口
 * 
 * @author Echo of Memories
 */
public interface UserService extends IService<User> {
    
    /**
     * 用户登录
     */
    User login(String username, String password);
    
    /**
     * 用户注册
     */
    User register(User user);
    
    /**
     * 根据用户名查询用户
     */
    User getByUsername(String username);
    
    /**
     * 根据邮箱查询用户
     */
    User getByEmail(String email);
    
    /**
     * 分页查询用户
     */
    Page<User> getUserPage(PageRequest pageRequest);
    
    /**
     * 更新用户密码
     */
    boolean updatePassword(Long userId, String oldPassword, String newPassword);
    
    /**
     * 重置密码
     */
    boolean resetPassword(Long userId, String newPassword);
    
    /**
     * 更新用户状态
     */
    boolean updateStatus(Long userId, Integer status);
    
    /**
     * 带筛选条件的分页查询用户
     */
    Page<User> getUserPageWithFilter(PageRequest pageRequest, String role, String keyword);
    
    /**
     * 更新用户角色
     */
    boolean updateRole(Long userId, String role);
    
    /**
     * 获取用户统计数据
     */
    java.util.Map<String, Object> getUserStatistics(Long userId);
    
}