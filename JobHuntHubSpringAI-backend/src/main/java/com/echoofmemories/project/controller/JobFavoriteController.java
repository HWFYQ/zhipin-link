package com.echoofmemories.project.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.echoofmemories.project.common.Result;
import com.echoofmemories.project.entity.JobFavorite;
import com.echoofmemories.project.security.SecurityUtils;
import com.echoofmemories.project.service.JobFavoriteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "职位收藏", description = "职位收藏相关接口")
@RestController
@RequestMapping("/favorite")
@RequiredArgsConstructor
public class JobFavoriteController {

    private final JobFavoriteService jobFavoriteService;

    @Operation(summary = "收藏职位")
    @PostMapping("/{jobId}")
    public Result<String> addFavorite(@PathVariable Long jobId) {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            boolean success = jobFavoriteService.addFavorite(jobId, userId);
            return success ? Result.success("收藏成功") : Result.error("收藏失败");
        } catch (Exception e) {
            return Result.error("收藏失败: " + e.getMessage());
        }
    }

    @Operation(summary = "取消收藏")
    @DeleteMapping("/{jobId}")
    public Result<String> removeFavorite(@PathVariable Long jobId) {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            boolean success = jobFavoriteService.removeFavorite(jobId, userId);
            return success ? Result.success("取消收藏成功") : Result.error("取消收藏失败");
        } catch (Exception e) {
            return Result.error("取消收藏失败: " + e.getMessage());
        }
    }

    @Operation(summary = "查询收藏列表")
    @GetMapping("/list")
    public Result<IPage<JobFavorite>> getFavoriteList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            IPage<JobFavorite> favorites = jobFavoriteService.getFavoritesByUserId(page, pageSize, userId);
            return Result.success(favorites);
        } catch (Exception e) {
            return Result.error("查询收藏列表失败: " + e.getMessage());
        }
    }

    @Operation(summary = "检查是否已收藏")
    @GetMapping("/check/{jobId}")
    public Result<Boolean> checkFavorite(@PathVariable Long jobId) {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            boolean exists = jobFavoriteService.checkFavoriteExists(jobId, userId);
            return Result.success(exists);
        } catch (Exception e) {
            return Result.error("检查收藏状态失败: " + e.getMessage());
        }
    }
}
