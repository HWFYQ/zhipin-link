package com.echoofmemories.project.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("sys_job_favorite")
public class JobFavorite implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    @NotNull(message = "职位ID不能为空")
    private Long jobId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    private Integer deleted;

    @TableField(exist = false)
    private String jobTitle;

    @TableField(exist = false)
    private String companyName;

    @TableField(exist = false)
    private String companyLogo;

    @TableField(exist = false)
    private String location;

    @TableField(exist = false)
    private Integer salaryMin;

    @TableField(exist = false)
    private Integer salaryMax;

    @TableField(exist = false)
    private Integer jobStatus;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
