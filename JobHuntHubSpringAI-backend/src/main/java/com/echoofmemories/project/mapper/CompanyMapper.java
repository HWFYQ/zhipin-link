package com.echoofmemories.project.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.echoofmemories.project.entity.Company;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface CompanyMapper extends BaseMapper<Company> {

    IPage<Company> selectCompanyPage(Page<Company> page,
            @Param("name") String name,
            @Param("industry") String industry,
            @Param("certificationStatus") Integer certificationStatus);

    Company selectCompanyWithCreator(@Param("id") Long id);
}
