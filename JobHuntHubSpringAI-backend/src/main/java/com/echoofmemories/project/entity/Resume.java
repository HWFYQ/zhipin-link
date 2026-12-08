package com.echoofmemories.project.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("sys_resume")
public class Resume implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    @NotBlank(message = "姓名不能为空")
    private String name;

    private String gender;

    private Integer age;

    private String phone;

    private String email;

    private String avatar;

    private String jobIntention;

    private String expectedSalary;

    private String educationExperience;

    private String workExperience;

    private String projectExperience;

    private String skills;

    private String selfEvaluation;

    private Integer isDefault;

    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    private Integer deleted;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
