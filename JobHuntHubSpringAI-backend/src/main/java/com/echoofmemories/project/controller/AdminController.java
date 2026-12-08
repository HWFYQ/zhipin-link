package com.echoofmemories.project.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.echoofmemories.project.common.Result;
import com.echoofmemories.project.dto.AdminStatistics;
import com.echoofmemories.project.dto.PageRequest;
import com.echoofmemories.project.entity.FileInfo;
import com.echoofmemories.project.entity.User;
import com.echoofmemories.project.security.annotation.RequireRole;
import com.echoofmemories.project.service.FileService;
import com.echoofmemories.project.service.StatisticsService;
import com.echoofmemories.project.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理员控制器
 * 
 * @author Echo of Memories
 */
@Tag(name = "管理员管理", description = "管理员相关接口")
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@RequireRole("admin")
public class AdminController {
    
    private final UserService userService;
    private final FileService fileService;
    private final StatisticsService statisticsService;
    
    @Operation(summary = "获取系统概览统计")
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> getDashboard() {
        AdminStatistics stats = statisticsService.getAdminStatistics();
        
        Map<String, Object> dashboard = new HashMap<>();
        dashboard.put("totalUsers", stats.getUserCount());
        dashboard.put("userCount", stats.getUserCount());
        dashboard.put("activeUsers", stats.getActiveUsers());
        dashboard.put("jobseekerCount", stats.getJobseekerCount());
        dashboard.put("recruiterCount", stats.getRecruiterCount());
        dashboard.put("adminCount", stats.getAdminCount());
        dashboard.put("newUsersToday", stats.getNewUsersToday());
        dashboard.put("weekNewUsers", stats.getWeekNewUsers());
        dashboard.put("companyCount", stats.getCompanyCount());
        dashboard.put("certifiedCompanyCount", stats.getCertifiedCompanyCount());
        dashboard.put("newCompaniesToday", stats.getNewCompaniesToday());
        dashboard.put("jobCount", stats.getJobCount());
        dashboard.put("activeJobCount", stats.getActiveJobCount());
        dashboard.put("pausedJobCount", stats.getPausedJobCount());
        dashboard.put("closedJobCount", stats.getClosedJobCount());
        dashboard.put("newJobsToday", stats.getNewJobsToday());
        dashboard.put("applicationCount", stats.getApplicationCount());
        dashboard.put("pendingApplications", stats.getPendingApplications());
        dashboard.put("hiredApplications", stats.getHiredApplications());
        dashboard.put("newApplicationsToday", stats.getNewApplicationsToday());
        dashboard.put("interviewCount", stats.getInterviewCount());
        dashboard.put("resumeCount", stats.getResumeCount());
        dashboard.put("onlineUsers", stats.getOnlineUsers());
        dashboard.put("pendingCertifications", stats.getPendingCertifications());
        dashboard.put("pendingJobs", stats.getPendingJobs());
        
        return Result.success(dashboard);
    }
    
    @Operation(summary = "管理员获取用户列表")
    @GetMapping("/users")
    public Result<Page<User>> getUserList(PageRequest pageRequest) {
        Page<User> userPage = userService.getUserPage(pageRequest);
        userPage.getRecords().forEach(user -> user.setPassword(null));
        return Result.success(userPage);
    }
    
    @Operation(summary = "管理员分页获取用户列表")
    @GetMapping("/users/page")
    public Result<Page<User>> getUserPage(PageRequest pageRequest,
                                          @RequestParam(value = "role", required = false) String role,
                                          @RequestParam(value = "keyword", required = false) String keyword) {
        Page<User> userPage = userService.getUserPageWithFilter(pageRequest, role, keyword);
        userPage.getRecords().forEach(user -> user.setPassword(null));
        return Result.success(userPage);
    }
    
    @Operation(summary = "管理员创建用户")
    @PostMapping("/users")
    public Result<User> createUser(@RequestBody User user) {
        User newUser = userService.register(user);
        return Result.success("用户创建成功", newUser);
    }
    
    @Operation(summary = "管理员更新用户信息")
    @PutMapping("/users/{id}")
    public Result<String> updateUser(@PathVariable Long id, @RequestBody User user) {
        user.setId(id);
        boolean updated = userService.updateById(user);
        if (updated) {
            return Result.success("用户信息更新成功");
        } else {
            return Result.error("用户信息更新失败");
        }
    }
    
    @Operation(summary = "管理员删除用户")
    @DeleteMapping("/users/{id}")
    public Result<String> deleteUser(@PathVariable Long id) {
        boolean deleted = userService.removeById(id);
        if (deleted) {
            return Result.success("用户删除成功");
        } else {
            return Result.error("用户删除失败");
        }
    }
    
    @Operation(summary = "管理员批量删除用户")
    @DeleteMapping("/users/batch")
    public Result<String> batchDeleteUsers(@RequestBody List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Result.error("请选择要删除的用户");
        }
        boolean deleted = userService.removeByIds(userIds);
        if (deleted) {
            return Result.success("批量删除成功，共删除 " + userIds.size() + " 个用户");
        } else {
            return Result.error("批量删除失败");
        }
    }
    
    @Operation(summary = "管理员更新用户状态")
    @PutMapping("/users/{id}/status")
    public Result<String> updateUserStatus(@PathVariable Long id, @RequestParam Integer status) {
        boolean updated = userService.updateStatus(id, status);
        if (updated) {
            return Result.success("用户状态更新成功");
        } else {
            return Result.error("用户状态更新失败");
        }
    }
    
    @Operation(summary = "管理员重置用户密码")
    @PutMapping("/users/{id}/reset-password")
    public Result<String> resetUserPassword(@PathVariable Long id, @RequestParam String newPassword) {
        boolean reset = userService.resetPassword(id, newPassword);
        if (reset) {
            return Result.success("密码重置成功");
        } else {
            return Result.error("密码重置失败");
        }
    }
    
    @Operation(summary = "管理员修改用户角色")
    @PutMapping("/users/role")
    public Result<String> updateUserRole(@RequestBody Map<String, Object> params) {
        Long userId = Long.valueOf(params.get("userId").toString());
        String role = params.get("role").toString();
        boolean updated = userService.updateRole(userId, role);
        if (updated) {
            return Result.success("角色修改成功");
        } else {
            return Result.error("角色修改失败");
        }
    }
    
    @Operation(summary = "获取用户统计数据")
    @GetMapping("/users/{id}/statistics")
    public Result<Map<String, Object>> getUserStatistics(@PathVariable Long id) {
        Map<String, Object> statistics = userService.getUserStatistics(id);
        return Result.success(statistics);
    }
    
    @Operation(summary = "管理员获取文件列表")
    @GetMapping("/files")
    public Result<Page<FileInfo>> getFileList(PageRequest pageRequest,
                                             @RequestParam(value = "userId", required = false) Long userId,
                                             @RequestParam(value = "fileType", required = false) String fileType) {
        Page<FileInfo> filePage = fileService.getFilePage(pageRequest, userId, fileType);
        return Result.success(filePage);
    }
    
    @Operation(summary = "管理员删除文件")
    @DeleteMapping("/files/{id}")
    public Result<String> deleteFile(@PathVariable Long id) {
        // 管理员可以删除任意文件，这里传入一个特殊的管理员ID
        boolean deleted = fileService.removeById(id);
        if (deleted) {
            return Result.success("文件删除成功");
        } else {
            return Result.error("文件删除失败");
        }
    }
    
    @Operation(summary = "获取系统信息")
    @GetMapping("/system/info")
    public Result<Map<String, Object>> getSystemInfo() {
        Map<String, Object> systemInfo = new HashMap<>();
        systemInfo.put("systemName", "Echo of Memories Project");
        systemInfo.put("version", "1.0.0");
        systemInfo.put("javaVersion", System.getProperty("java.version"));
        systemInfo.put("osName", System.getProperty("os.name"));
        systemInfo.put("osArch", System.getProperty("os.arch"));
        
        // 内存信息
        Runtime runtime = Runtime.getRuntime();
        long totalMemory = runtime.totalMemory();
        long freeMemory = runtime.freeMemory();
        long usedMemory = totalMemory - freeMemory;
        
        Map<String, Object> memoryInfo = new HashMap<>();
        memoryInfo.put("total", totalMemory / 1024 / 1024 + " MB");
        memoryInfo.put("used", usedMemory / 1024 / 1024 + " MB");
        memoryInfo.put("free", freeMemory / 1024 / 1024 + " MB");
        
        systemInfo.put("memory", memoryInfo);
        
        return Result.success(systemInfo);
    }
    
}
