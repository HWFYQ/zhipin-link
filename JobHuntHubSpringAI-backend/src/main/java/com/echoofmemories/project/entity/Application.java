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
@TableName("sys_application")
public class Application implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    @NotNull(message = "职位ID不能为空")
    private Long jobId;

    @NotNull(message = "简历ID不能为空")
    private Long resumeId;

    private Integer status;

    private LocalDateTime statusUpdateTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    private Integer deleted;

    @TableField(exist = false)
    private String jobTitle;

    @TableField(exist = false)
    private String companyName;

    @TableField(exist = false)
    private Long companyId;

    @TableField(exist = false)
    private String companyLogo;

    @TableField(exist = false)
    private String location;

    @TableField(exist = false)
    private Integer salaryMin;

    @TableField(exist = false)
    private Integer salaryMax;

    @TableField(exist = false)
    private String applicantName;

    @TableField(exist = false)
    private String applicantPhone;

    @TableField(exist = false)
    private String applicantEmail;

    @TableField(exist = false)
    private String applicantAvatar;

    @TableField(exist = false)
    private String resumeName;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
