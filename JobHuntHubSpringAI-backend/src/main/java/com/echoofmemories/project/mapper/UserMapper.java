package com.echoofmemories.project.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.echoofmemories.project.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;

/**
 * 用户数据访问层
 * 
 * @author Echo of Memories
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * 根据用户名查询用户
     */
    User selectByUsername(@Param("username") String username);

    /**
     * 根据邮箱查询用户
     */
    User selectByEmail(@Param("email") String email);

    /**
     * 根据用户名、角色、状态查询用户列表
     */
    List<User> selectUserListWithCompany(@Param("username") String username,
            @Param("role") String role,
            @Param("status") Integer status);

    /**
     * 根据关键词、角色、状态分页查询用户
     */
    IPage<User> selectUserPageWithCompany(IPage<User> page,
            @Param("keyword") String keyword,
            @Param("role") String role,
            @Param("status") Integer status);
}