package com.echoofmemories.project.mapper;

import org.apache.ibatis.annotations.Update;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.echoofmemories.project.entity.ChatMessage;
import org.apache.ibatis.annotations.Mapper;

/**
 * 聊天消息Mapper接口
 * 
 * @author EchoOfMemories
 * @since 2025-01-19
 */
@Mapper
public interface ChatMessageMapper extends BaseMapper<ChatMessage> {
    /**
     * 创建表
     */
    @Update("CREATE TABLE IF NOT EXISTS `tb_chat_message` (" +
            "    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '消息ID'," +
            "    `interview_id` BIGINT(20) NOT NULL COMMENT '面试ID'," +
            "    `sender_id` BIGINT(20) NOT NULL COMMENT '发送者ID'," +
            "    `receiver_id` BIGINT(20) NOT NULL COMMENT '接收者ID'," +
            "    `content` LONGTEXT NOT NULL COMMENT '消息内容'," +
            "    `type` INT(1) NOT NULL DEFAULT 0 COMMENT '消息类型 (0-文本, 1-图片, 2-系统消息)'," +
            "    `is_read` INT(1) NOT NULL DEFAULT 0 COMMENT '是否已读 (0-未读, 1-已读)'," +
            "    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'," +
            "    `deleted` INT(1) NOT NULL DEFAULT 0 COMMENT '是否删除 (0-未删除, 1-已删除)'," +
            "    PRIMARY KEY (`id`)," +
            "    KEY `idx_interview_id` (`interview_id`)," +
            "    KEY `idx_sender_id` (`sender_id`)," +
            "    KEY `idx_receiver_id` (`receiver_id`)," +
            "    KEY `idx_create_time` (`create_time`)" +
            ") ENGINE = InnoDB AUTO_INCREMENT = 1 DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '聊天消息表'")
    void createTable();
}
