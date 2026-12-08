package com.echoofmemories.project.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.echoofmemories.project.entity.Company;

public interface CompanyService extends IService<Company> {

    IPage<Company> getCompanyPage(Integer page, Integer pageSize, String name, String industry,
            Integer certificationStatus);

    Company getCompanyWithCreator(Long id);

    Company getMyCompany(Long userId);

    boolean createCompany(Company company, Long userId);

    boolean updateCompany(Company company, Long userId);

    boolean deleteCompany(Long id, Long userId);

    boolean updateCertificationStatus(Long id, Integer status, Long userId);
}
