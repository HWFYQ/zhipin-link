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
@TableName("sys_company")
public class Company implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @NotBlank(message = "企业名称不能为空")
    private String name;

    private String logo;

    private String industry;

    private String scale;

    private String intro;

    private String address;

    private String contactPerson;

    private String contactPhone;

    private String website;

    private Integer certificationStatus;

    private Long userId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    private Integer deleted;

    @TableField(exist = false)
    private String creatorName;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
