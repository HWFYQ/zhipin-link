package com.echoofmemories.project.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@TableName("sys_interview")
public class Interview implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @NotNull(message = "投递记录ID不能为空")
    private Long applicationId;

    private Long userId;

    private Long recruiterId;

    private Long jobId;

    private LocalDateTime interviewTime;

    private String interviewLocation;

    private String interviewType;

    private String contactPerson;

    private String contactPhone;

    private String notes;

    private Integer status;

    private String cancelReason;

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
    private String companyLogo;

    @TableField(exist = false)
    private String applicantName;

    @TableField(exist = false)
    private String recruiterName;
    
    @TableField(exist = false)
    private String jobseekerAvatar;
    
    @TableField(exist = false)
    private String recruiterAvatar;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
