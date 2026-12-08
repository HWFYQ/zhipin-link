package com.echoofmemories.project.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.echoofmemories.project.common.Result;
import com.echoofmemories.project.dto.CompanyRequest;
import com.echoofmemories.project.dto.UpdateCertificationStatusRequest;
import com.echoofmemories.project.entity.Company;
import com.echoofmemories.project.security.SecurityUtils;
import com.echoofmemories.project.service.CompanyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Tag(name = "企业管理", description = "企业相关接口")
@RestController
@RequestMapping("/company")
@RequiredArgsConstructor
public class CompanyController {

    private final CompanyService companyService;

    @Operation(summary = "分页查询企业列表")
    @GetMapping("/page")
    public Result<IPage<Company>> getCompanyPage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String industry,
            @RequestParam(required = false) Integer certificationStatus) {
        try {
            IPage<Company> companyPage = companyService.getCompanyPage(page, pageSize, name, industry,
                    certificationStatus);
            return Result.success(companyPage);
        } catch (Exception e) {
            return Result.error("查询企业列表失败: " + e.getMessage());
        }
    }

    @Operation(summary = "获取当前HR的企业信息")
    @GetMapping("/my")
    public Result<Company> getMyCompany() {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            Company company = companyService.getMyCompany(userId);
            if (company == null) {
                return Result.success(null);
            }
            return Result.success(company);
        } catch (Exception e) {
            return Result.error("获取企业信息失败: " + e.getMessage());
        }
    }

    @Operation(summary = "根据ID查询企业详情")
    @GetMapping("/{id}")
    public Result<Company> getCompanyById(@PathVariable Long id) {
        try {
            Company company = companyService.getCompanyWithCreator(id);
            if (company == null) {
                return Result.error("企业不存在");
            }
            return Result.success(company);
        } catch (Exception e) {
            return Result.error("查询企业详情失败: " + e.getMessage());
        }
    }

    @Operation(summary = "创建企业")
    @PostMapping
    public Result<String> createCompany(@Valid @RequestBody CompanyRequest request) {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            Company company = new Company();
            BeanUtils.copyProperties(request, company);
            boolean success = companyService.createCompany(company, userId);
            return success ? Result.success("创建企业成功") : Result.error("创建企业失败");
        } catch (Exception e) {
            return Result.error("创建企业失败: " + e.getMessage());
        }
    }

    @Operation(summary = "更新企业信息")
    @PutMapping
    public Result<String> updateCompany(@Valid @RequestBody CompanyRequest request) {
        try {
            if (request.getId() == null) {
                return Result.error("企业ID不能为空");
            }
            Long userId = SecurityUtils.getCurrentUserId();
            Company company = new Company();
            BeanUtils.copyProperties(request, company);
            boolean success = companyService.updateCompany(company, userId);
            return success ? Result.success("更新企业信息成功") : Result.error("更新企业信息失败");
        } catch (Exception e) {
            return Result.error("更新企业信息失败: " + e.getMessage());
        }
    }

    @Operation(summary = "删除企业")
    @DeleteMapping("/{id}")
    public Result<String> deleteCompany(@PathVariable Long id) {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            boolean success = companyService.deleteCompany(id, userId);
            return success ? Result.success("删除企业成功") : Result.error("删除企业失败");
        } catch (Exception e) {
            return Result.error("删除企业失败: " + e.getMessage());
        }
    }

    @Operation(summary = "更新企业认证状态")
    @PutMapping("/certification")
    public Result<String> updateCertificationStatus(@Valid @RequestBody UpdateCertificationStatusRequest request) {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            boolean success = companyService.updateCertificationStatus(request.getCompanyId(), request.getStatus(),
                    userId);
            return success ? Result.success("更新认证状态成功") : Result.error("更新认证状态失败");
        } catch (Exception e) {
            return Result.error("更新认证状态失败: " + e.getMessage());
        }
    }
}
