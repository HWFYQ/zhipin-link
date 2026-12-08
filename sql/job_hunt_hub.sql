/*
 Navicat Premium Dump SQL

 Source Server         : 本地数据库
 Source Server Type    : MySQL
 Source Server Version : 80036 (8.0.36)
 Source Host           : localhost:3306
 Source Schema         : job_hunt_hub

 Target Server Type    : MySQL
 Target Server Version : 80036 (8.0.36)
 File Encoding         : 65001

 Date: 12/08/2026 14:46:34
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for sys_application
-- ----------------------------
DROP TABLE IF EXISTS `sys_application`;
CREATE TABLE `sys_application`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '投递ID',
  `user_id` bigint NOT NULL COMMENT '求职者用户ID',
  `job_id` bigint NOT NULL COMMENT '职位ID',
  `resume_id` bigint NOT NULL COMMENT '简历ID',
  `status` int NOT NULL DEFAULT 0 COMMENT '投递状态 (0-待查看, 1-已查看, 2-初选通过, 3-面试邀约, 4-已录用, 5-已拒绝)',
  `status_update_time` datetime NULL DEFAULT NULL COMMENT '状态更新时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int NOT NULL DEFAULT 0 COMMENT '是否删除 (0-未删除, 1-已删除)',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_job_id`(`job_id` ASC) USING BTREE,
  INDEX `idx_resume_id`(`resume_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 25 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '投递记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_application
-- ----------------------------
INSERT INTO `sys_application` VALUES (1, 3, 1, 1, 3, '2025-03-05 15:00:00', '2025-03-01 14:00:00', '2025-03-05 15:00:00', 0);
INSERT INTO `sys_application` VALUES (2, 3, 3, 1, 2, '2025-03-06 16:00:00', '2025-03-03 14:00:00', '2025-03-06 16:00:00', 0);
INSERT INTO `sys_application` VALUES (3, 3, 18, 1, 1, '2025-03-19 10:00:00', '2025-03-18 14:00:00', '2025-03-19 10:00:00', 0);
INSERT INTO `sys_application` VALUES (4, 3, 21, 1, 1, '2026-08-12 11:50:59', '2025-03-21 14:00:00', '2025-03-21 14:00:00', 0);
INSERT INTO `sys_application` VALUES (5, 4, 2, 2, 2, '2025-03-07 16:00:00', '2025-03-02 14:30:00', '2025-03-07 16:00:00', 0);
INSERT INTO `sys_application` VALUES (6, 4, 5, 2, 1, '2025-03-08 10:00:00', '2025-03-05 14:30:00', '2025-03-08 10:00:00', 0);
INSERT INTO `sys_application` VALUES (7, 4, 29, 2, 4, '2025-03-30 16:00:00', '2025-03-29 14:30:00', '2025-03-30 16:00:00', 0);
INSERT INTO `sys_application` VALUES (8, 4, 30, 2, 4, '2026-08-11 16:29:58', '2025-03-30 14:30:00', '2025-03-31 15:00:00', 0);
INSERT INTO `sys_application` VALUES (9, 5, 2, 3, 3, '2025-03-08 15:00:00', '2025-03-02 15:00:00', '2025-03-08 15:00:00', 0);
INSERT INTO `sys_application` VALUES (10, 5, 6, 3, 2, '2025-03-09 16:00:00', '2025-03-06 15:00:00', '2025-03-09 16:00:00', 0);
INSERT INTO `sys_application` VALUES (11, 5, 11, 3, 1, '2025-03-12 10:00:00', '2025-03-11 15:00:00', '2025-03-12 10:00:00', 0);
INSERT INTO `sys_application` VALUES (12, 5, 22, 3, 0, NULL, '2025-03-22 15:00:00', '2025-03-22 15:00:00', 0);
INSERT INTO `sys_application` VALUES (13, 6, 4, 4, 2, '2025-03-10 16:00:00', '2025-03-04 15:30:00', '2025-03-10 16:00:00', 0);
INSERT INTO `sys_application` VALUES (14, 6, 9, 4, 1, '2025-03-11 10:00:00', '2025-03-09 15:30:00', '2025-03-11 10:00:00', 0);
INSERT INTO `sys_application` VALUES (15, 6, 23, 4, 0, NULL, '2025-03-23 15:30:00', '2025-03-23 15:30:00', 0);
INSERT INTO `sys_application` VALUES (16, 7, 8, 5, 3, '2025-03-12 15:00:00', '2025-03-08 16:00:00', '2025-03-12 15:00:00', 0);
INSERT INTO `sys_application` VALUES (17, 7, 22, 5, 2, '2025-03-24 16:00:00', '2025-03-22 16:00:00', '2025-03-24 16:00:00', 0);
INSERT INTO `sys_application` VALUES (18, 7, 31, 5, 5, '2025-03-31 16:00:00', '2025-03-31 16:00:00', '2025-03-31 16:00:00', 0);
INSERT INTO `sys_application` VALUES (19, 3, 14, 1, 1, '2025-03-15 10:00:00', '2025-03-14 14:00:00', '2025-03-15 10:00:00', 0);
INSERT INTO `sys_application` VALUES (20, 4, 29, 7, 0, NULL, '2025-03-29 15:00:00', '2025-03-29 15:00:00', 0);
INSERT INTO `sys_application` VALUES (21, 5, 29, 3, 0, NULL, '2025-03-29 16:00:00', '2025-03-29 16:00:00', 0);
INSERT INTO `sys_application` VALUES (22, 3, 20, 1, 2, '2025-03-21 16:00:00', '2025-03-20 14:00:00', '2025-03-21 16:00:00', 0);
INSERT INTO `sys_application` VALUES (23, 3, 30, 1, 2, '2026-08-12 11:51:05', '2026-08-11 16:12:51', '2026-08-11 16:12:51', 0);
INSERT INTO `sys_application` VALUES (24, 4, 27, 2, 0, '2026-08-12 11:49:24', '2026-08-12 11:49:24', '2026-08-12 11:49:24', 0);

-- ----------------------------
-- Table structure for sys_company
-- ----------------------------
DROP TABLE IF EXISTS `sys_company`;
CREATE TABLE `sys_company`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '企业ID',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '企业名称',
  `logo` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '企业Logo',
  `industry` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '所属行业',
  `scale` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '企业规模',
  `intro` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '企业简介',
  `address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '企业地址',
  `contact_person` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '联系人',
  `contact_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '联系电话',
  `website` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '企业官网',
  `certification_status` int NOT NULL DEFAULT 0 COMMENT '认证状态 (0-未认证, 1-认证中, 2-已认证, 3-认证失败)',
  `user_id` bigint NOT NULL COMMENT '创建者用户ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int NOT NULL DEFAULT 0 COMMENT '是否删除 (0-未删除, 1-已删除)',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_industry`(`industry` ASC) USING BTREE,
  INDEX `idx_certification_status`(`certification_status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '企业信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_company
-- ----------------------------
INSERT INTO `sys_company` VALUES (1, '腾讯科技有限公司', 'https://img2.baidu.com/it/u=4254255344,3391839954&fm=253&fmt=auto&app=138&f=JPEG?w=993&h=500', '互联网', '10000人以上', '<p><strong>腾讯科技有限公司</strong>成立于1998年11月，是中国领先的互联网增值服务提供商之一，也是全球最大的互联网公司之一。</p><p><strong>核心业务：</strong></p><ul><li><strong>社交平台：</strong>微信（WeChat）、QQ，连接数亿用户，构建强大的社交生态</li><li><strong>数字内容：</strong>腾讯视频、QQ音乐、腾讯游戏等，提供优质的娱乐内容</li><li><strong>金融科技：</strong>微信支付、财付通，打造便捷的移动支付体验</li><li><strong>企业服务：</strong>腾讯云、企业微信，助力产业数字化升级</li><li><strong>人工智能：</strong>腾讯AI Lab、优图实验室，引领前沿技术创新</li></ul><p><strong>企业文化：</strong></p><p>腾讯始终秉持\"用户为本，科技向善\"的使命，追求\"最受尊敬的互联网企业\"的愿景。公司倡导\"正直、进取、合作、创新\"的价值观，鼓励员工在开放、包容的环境中发挥创造力。</p><p><strong>发展历程：</strong></p><ul><li>1998年：公司成立，推出OICQ（QQ前身）</li><li>2004年：香港联交所主板上市（股票代码：00700）</li><li>2011年：推出微信，开启移动互联网时代</li><li>2017年：市值突破5000亿美元，成为亚洲市值最高公司</li><li>2024年：全球员工超过10万人，业务覆盖全球100多个国家</li></ul><p><strong>工作环境：</strong></p><p>腾讯总部位于深圳腾讯滨海大厦，拥有现代化的办公环境和完善的配套设施。公司提供弹性工作制、员工餐厅、健身房、休闲娱乐区等福利，注重工作与生活的平衡。同时设有北京、上海、成都等多个研发中心，为员工提供广阔的发展平台。</p><p><strong>人才发展：</strong></p><p>腾讯重视人才培养，建立了完善的培训体系和职业发展通道。公司提供具有竞争力的薪酬福利、股票期权、年度体检、带薪年假等，致力于打造最佳雇主品牌。</p>', '广东省深圳市南山区科技园', 'HR张经理', '13800001001', 'https://www.tencent.com', 2, 8, '2025-01-15 11:00:00', '2025-01-15 11:00:00', 0);
INSERT INTO `sys_company` VALUES (2, '阿里巴巴集团', 'https://img1.baidu.com/it/u=741567813,2617577660&fm=253&fmt=auto&app=120&f=PNG?w=1205&h=800', '互联网', '10000人以上', '<p><strong>阿里巴巴集团</strong>创立于1999年，是以电子商务为核心，包括云计算、数字媒体及娱乐、创新及其他业务的综合性互联网公司。</p><p><strong>核心业务：</strong></p><ul><li><strong>电商平台：</strong>淘宝、天猫、1688等，构建完整的电商生态系统</li><li><strong>云计算：</strong>阿里云，中国最大的云服务提供商，全球领先的云计算平台</li><li><strong>数字金融：</strong>蚂蚁集团（关联公司），支付宝服务超10亿用户</li><li><strong>物流网络：</strong>菜鸟网络，打造全球智能物流骨干网</li><li><strong>本地生活：</strong>饿了么、口碑，提供便捷的本地服务</li><li><strong>数字娱乐：</strong>优酷、阿里影业、阿里音乐，丰富数字内容生态</li></ul><p><strong>企业使命与价值观：</strong></p><p>阿里巴巴的使命是\"让天下没有难做的生意\"，愿景是\"活102年，成为一家好公司\"。公司倡导\"客户第一、员工第二、股东第三\"的价值观，坚持\"因为信任，所以简单\"的文化理念。</p><p><strong>发展里程碑：</strong></p><ul><li>1999年：马云等18位创始人创立阿里巴巴</li><li>2003年：创立淘宝网，开启C2C电商时代</li><li>2009年：创建阿里云，开启云计算业务</li><li>2014年：纽约证券交易所上市，创下当时全球最大IPO纪录</li><li>2019年：香港联交所二次上市</li><li>2024年：年度活跃消费者超13亿，业务覆盖全球200多个国家和地区</li></ul><p><strong>创新与技术：</strong></p><p>阿里巴巴达摩院专注前沿技术研究，在人工智能、量子计算、区块链等领域取得重大突破。公司每年投入超过1000亿元用于技术研发，在全球拥有多个研发中心，致力于用科技解决社会问题。</p><p><strong>工作环境与福利：</strong></p><p>阿里巴巴总部位于杭州西溪园区，拥有\"阿里味\"浓厚的工作氛围。公司提供竞争力的薪酬、股权激励、免费三餐、健身房、员工宿舍等完善福利，实行\"996福报\"工作制度的同时也在逐步优化工作时长，注重员工身心健康。设有完善的晋升机制和培训体系，鼓励员工创新和成长。</p>', '浙江省杭州市余杭区文一西路969号', 'HR李经理', '13800001002', 'https://www.alibaba.com', 2, 9, '2025-01-20 11:00:00', '2025-01-20 11:00:00', 0);
INSERT INTO `sys_company` VALUES (3, '字节跳动', 'https://img1.baidu.com/it/u=2158918291,2192799525&fm=253&fmt=auto&app=138&f=JPEG?w=750&h=500', '互联网', '10000人以上', '<p><strong>字节跳动</strong>成立于2012年3月，是一家全球化的互联网科技公司，致力于通过先进的AI技术连接人与信息。</p><p><strong>核心产品：</strong></p><ul><li><strong>抖音/TikTok：</strong>全球领先的短视频平台，日活跃用户超8亿，TikTok覆盖150多个国家</li><li><strong>今日头条：</strong>智能信息分发平台，开创个性化推荐时代</li><li><strong>西瓜视频：</strong>中长视频平台，聚焦PGC内容</li><li><strong>抖音电商：</strong>兴趣电商新模式，连接内容与商品</li><li><strong>飞书：</strong>新一代企业协作平台，提升组织效率</li><li><strong>懂车帝：</strong>专业汽车内容平台</li><li><strong>番茄小说：</strong>免费在线阅读平台</li></ul><p><strong>技术创新：</strong></p><p>字节跳动以AI技术为核心驱动力，在推荐算法、计算机视觉、自然语言处理等领域处于行业领先地位。公司拥有强大的技术团队，在北京、上海、深圳、杭州、美国硅谷等地设有AI Lab，持续推动技术创新与应用。</p><p><strong>企业文化：</strong></p><p>字节跳动倡导\"始终创业\"的文化理念，坚持\"追求极致、务实敢为、开放谦逊、坦诚清晰、始终创业\"的核心价值观。公司鼓励员工保持好奇心，勇于尝试新事物，在快速迭代中不断成长。</p><p><strong>发展历程：</strong></p><ul><li>2012年：公司成立，推出今日头条</li><li>2016年：推出抖音，短视频业务快速增长</li><li>2017年：推出国际版TikTok，开启全球化战略</li><li>2019年：估值超750亿美元，成为全球估值最高的创业公司</li><li>2020年：飞书上线，进军企业服务市场</li><li>2024年：全球员工超15万，业务覆盖全球150多个国家和地区</li></ul><p><strong>工作环境：</strong></p><p>字节跳动总部位于北京中关村，办公环境年轻、活力、扁平化。公司提供极具竞争力的薪资待遇、期权激励、免费三餐、健身房、按摩室、游戏室等福利。工作氛围开放包容，鼓励跨团队协作和创新。公司实行弹性工作制，注重工作效率而非工作时长。</p><p><strong>人才理念：</strong></p><p>字节跳动相信\"Context, not Control\"（情境管理，而非控制），给予员工充分的信任和自主权。公司建立了完善的培训体系和快速的晋升通道，为有才华、有激情的年轻人提供广阔的发展空间。无论是技术、产品、运营还是创意，只要你有能力，就能在这里找到施展才华的舞台。</p>', '北京市海淀区知春路48号', 'HR王经理', '13800001003', 'https://www.bytedance.com', 2, 10, '2025-01-25 11:00:00', '2025-01-25 11:00:00', 0);
INSERT INTO `sys_company` VALUES (4, '华为技术有限公司', 'https://img2.baidu.com/it/u=3407954509,4152291329&fm=253&fmt=auto&app=138&f=JPEG?w=1111&h=500', '制造业', '10000人以上', '华为是全球领先的ICT（信息与通信）基础设施和智能终端提供商。', '广东省深圳市龙岗区坂田华为基地', 'HR赵经理', '13800001004', 'https://www.huawei.com', 2, 11, '2025-02-01 11:00:00', '2025-02-01 11:00:00', 0);
INSERT INTO `sys_company` VALUES (5, '百度在线网络技术有限公司', 'https://img.icons8.com/color/96/baidu.png', '互联网', '5000-10000人', '百度是全球最大的中文搜索引擎及最大的中文网站。', '北京市海淀区上地十街10号', 'HR钱经理', '13800001005', 'https://www.baidu.com', 2, 12, '2025-02-05 11:00:00', '2025-02-05 11:00:00', 0);
INSERT INTO `sys_company` VALUES (6, '美团', 'https://img1.baidu.com/it/u=356941311,1260624716&fm=253&fmt=auto&app=138&f=JPEG?w=896&h=500', '互联网', '5000-10000人', '美团的使命是帮大家吃得更好，生活更好。', '北京市朝阳区望京东路6号', 'HR孙经理', '13800001006', 'https://www.meituan.com', 2, 13, '2025-02-10 11:00:00', '2025-02-10 11:00:00', 0);
INSERT INTO `sys_company` VALUES (7, '网易公司', 'https://img0.baidu.com/it/u=2300314765,3807631202&fm=253&fmt=auto&app=120&f=PNG?w=749&h=500', '互联网', '5000-10000人', '网易是中国领先的互联网技术公司。', '浙江省杭州市滨江区长河路网易大厦', 'HR周经理', '13800001007', 'https://www.163.com', 2, 14, '2025-02-15 11:00:00', '2025-02-15 11:00:00', 0);
INSERT INTO `sys_company` VALUES (8, '京东集团', 'https://img0.baidu.com/it/u=4181554956,118893954&fm=253&fmt=auto&app=120&f=PNG?w=1201&h=800', '互联网', '10000人以上', '京东是中国自营式电商企业。', '北京市大兴区亦庄经济开发区科创十一街18号', 'HR郑经理', '13800001008', 'https://www.jd.com', 2, 15, '2025-02-20 11:00:00', '2025-02-20 11:00:00', 0);
INSERT INTO `sys_company` VALUES (9, '小米科技有限公司', 'https://img2.baidu.com/it/u=666182290,1915839216&fm=253&fmt=auto&app=138&f=JPEG?w=586&h=500', '制造业', '5000-10000人', '小米是一家专注于智能硬件和电子产品研发的全球化移动互联网企业。', '北京市海淀区西二旗中路33号', 'HR张经理', '13800001001', 'https://www.mi.com', 2, 8, '2025-02-25 11:00:00', '2025-02-25 11:00:00', 0);
INSERT INTO `sys_company` VALUES (10, '滴滴出行科技有限公司', 'https://img1.baidu.com/it/u=188647367,365370714&fm=253&fmt=auto&app=138&f=JPEG?w=380&h=380', '互联网', '5000-10000人', '滴滴出行是涵盖出租车、专车、快车、顺风车、代驾及大巴等多项业务在内的一站式出行平台。', '北京市海淀区北四环西路66号', 'HR李经理', '13800001002', 'https://www.didiglobal.com', 2, 9, '2025-03-01 11:00:00', '2025-03-01 11:00:00', 0);

-- ----------------------------
-- Table structure for sys_file_info
-- ----------------------------
DROP TABLE IF EXISTS `sys_file_info`;
CREATE TABLE `sys_file_info`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '文件ID',
  `original_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '文件原始名称',
  `file_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '文件存储名称',
  `file_path` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '文件路径',
  `file_size` bigint NOT NULL COMMENT '文件大小（字节）',
  `file_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '文件类型',
  `mime_type` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT 'MIME类型',
  `extension` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '文件扩展名',
  `md5` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '文件MD5值',
  `file_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '文件访问URL',
  `user_id` bigint NOT NULL COMMENT '上传用户ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `deleted` int NOT NULL DEFAULT 0 COMMENT '是否删除 (0-未删除, 1-已删除)',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_md5`(`md5` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_file_type`(`file_type` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '文件信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_file_info
-- ----------------------------
INSERT INTO `sys_file_info` VALUES (1, '{DF8F910D-E8D0-4e06-902F-FAA167901D90}.png', '42943355ddd84ab6bb52d11c745195e2.png', 'https://img2.baidu.com/it/u=1167210865,82153054&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500', 251871, 'image', 'image/png', 'png', '42e6bb635804b4d67f3bba23ea548637', 'https://img2.baidu.com/it/u=1167210865,82153054&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500', 4, '2026-08-12 11:41:47', 0);

-- ----------------------------
-- Table structure for sys_interview
-- ----------------------------
DROP TABLE IF EXISTS `sys_interview`;
CREATE TABLE `sys_interview`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '面试ID',
  `application_id` bigint NOT NULL COMMENT '投递记录ID',
  `user_id` bigint NOT NULL COMMENT '求职者用户ID',
  `recruiter_id` bigint NOT NULL COMMENT '招聘者用户ID',
  `job_id` bigint NOT NULL COMMENT '职位ID',
  `interview_time` datetime NULL DEFAULT NULL COMMENT '面试时间',
  `interview_location` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '面试地点',
  `interview_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '面试方式(现场/视频/电话)',
  `contact_person` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '联系人',
  `contact_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '联系电话',
  `notes` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '面试说明',
  `status` int NOT NULL DEFAULT 0 COMMENT '面试状态 (0-待确认, 1-已确认, 2-已完成, 3-已取消)',
  `cancel_reason` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '取消原因',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int NOT NULL DEFAULT 0 COMMENT '是否删除 (0-未删除, 1-已删除)',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_application_id`(`application_id` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_recruiter_id`(`recruiter_id` ASC) USING BTREE,
  INDEX `idx_job_id`(`job_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_interview_time`(`interview_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 13 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '面试安排表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_interview
-- ----------------------------
INSERT INTO `sys_interview` VALUES (1, 1, 3, 8, 1, '2025-03-06 14:00:00', '深圳市南山区科技园腾讯大厦15楼会议室', '现场', 'HR张经理', '13800001001', '请提前10分钟到达，携带身份证和个人简历', 1, NULL, '2025-03-05 16:00:00', '2025-03-05 17:00:00', 0);
INSERT INTO `sys_interview` VALUES (2, 2, 3, 9, 3, '2025-03-08 15:00:00', '杭州市余杭区文一西路969号阿里巴巴园区', '现场', 'HR李经理', '13800001002', '技术面试，请准备算法题', 1, NULL, '2025-03-06 17:00:00', '2025-03-06 18:00:00', 0);
INSERT INTO `sys_interview` VALUES (3, 5, 4, 8, 2, '2025-03-09 10:00:00', '腾讯会议（会议号：123456789）', '视频', 'HR张经理', '13800001001', '视频面试，请提前测试设备', 2, NULL, '2025-03-07 17:00:00', '2025-03-09 11:00:00', 0);
INSERT INTO `sys_interview` VALUES (4, 7, 4, 10, 29, '2025-04-01 14:00:00', '电话面试', '电话', 'HR王经理', '13800001003', '电话初试，预计20分钟', 3, '已收到offer', '2025-03-30 17:00:00', '2025-03-30 17:00:00', 0);
INSERT INTO `sys_interview` VALUES (5, 9, 5, 8, 2, '2025-03-10 14:00:00', '深圳市南山区科技园腾讯大厦20楼', '现场', 'HR张经理', '13800001001', '终面，请着正装', 1, NULL, '2025-03-08 16:00:00', '2025-03-08 17:00:00', 0);
INSERT INTO `sys_interview` VALUES (6, 13, 6, 9, 4, '2025-03-12 15:00:00', '杭州市余杭区文一西路969号', '现场', 'HR李经理', '13800001002', '产品面试，请准备产品案例', 1, NULL, '2025-03-10 17:00:00', '2025-03-10 18:00:00', 0);
INSERT INTO `sys_interview` VALUES (7, 16, 7, 11, 8, '2025-03-14 10:00:00', '深圳市龙岗区坂田华为基地', '现场', 'HR赵经理', '13800001004', '设计面试，请携带作品集', 2, NULL, '2025-03-12 16:00:00', '2025-03-14 11:00:00', 0);
INSERT INTO `sys_interview` VALUES (8, 8, 4, 10, 30, '2025-04-02 10:00:00', '北京市海淀区知春路48号字节跳动', '现场', 'HR王经理', '13800001003', '二面，技术+HR', 3, '不想去了', '2025-03-31 16:00:00', '2025-03-31 16:00:00', 0);
INSERT INTO `sys_interview` VALUES (9, 10, 5, 13, 11, '2025-03-14 14:00:00', 'Zoom会议（会议号：987654321）', '视频', 'HR钱经理', '13800001005', '技术面试，请准备编程环境', 1, NULL, '2025-03-12 11:00:00', '2025-03-12 12:00:00', 0);
INSERT INTO `sys_interview` VALUES (10, 17, 7, 13, 22, '2025-03-26 15:00:00', '北京市朝阳区望京东路6号美团总部', '现场', 'HR孙经理', '13800001006', '设计面试，作品集讲解', 3, '个人原因取消', '2025-03-24 17:00:00', '2025-03-25 10:00:00', 0);
INSERT INTO `sys_interview` VALUES (11, 8, 4, 9, 30, '2026-08-11 17:00:00', '北京市海淀区', 'onsite', '李明辉', '18912345678', NULL, 3, '不想去了', '2026-08-11 16:25:48', '2026-08-11 16:25:48', 0);
INSERT INTO `sys_interview` VALUES (12, 23, 3, 9, 30, '2026-08-13 00:00:00', '112', 'onsite', '李明辉', '15612345678', NULL, 0, NULL, '2026-08-12 11:51:29', '2026-08-12 11:51:29', 0);

-- ----------------------------
-- Table structure for sys_job
-- ----------------------------
DROP TABLE IF EXISTS `sys_job`;
CREATE TABLE `sys_job`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '职位ID',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '职位名称',
  `company_id` bigint NOT NULL COMMENT '企业ID',
  `user_id` bigint NOT NULL COMMENT '发布者用户ID',
  `salary_min` int NULL DEFAULT NULL COMMENT '最低薪资(K)',
  `salary_max` int NULL DEFAULT NULL COMMENT '最高薪资(K)',
  `location` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '工作地点',
  `job_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '职位类型(全职/兼职/实习/远程)',
  `education` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '学历要求',
  `experience` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '经验要求',
  `description` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '职位描述',
  `requirements` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '职位要求',
  `status` int NOT NULL DEFAULT 1 COMMENT '职位状态 (0-草稿, 1-招聘中, 2-已暂停, 3-已关闭)',
  `view_count` int NOT NULL DEFAULT 0 COMMENT '浏览量',
  `application_count` int NOT NULL DEFAULT 0 COMMENT '投递量',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int NOT NULL DEFAULT 0 COMMENT '是否删除 (0-未删除, 1-已删除)',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_company_id`(`company_id` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_location`(`location` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 32 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '职位信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_job
-- ----------------------------
INSERT INTO `sys_job` VALUES (1, 'Java高级开发工程师', 1, 8, 25, 45, '深圳', '全职', '本科', '3-5年', '<p>负责公司核心业务系统的设计与开发</p><ul><li>参与系统架构设计</li><li>编写高质量代码</li><li>进行技术攻关</li></ul>', '<p>任职要求：</p><ul><li>3年以上Java开发经验</li><li>精通Spring Boot、MyBatis等框架</li><li>熟悉MySQL、Redis</li><li>有大型项目经验优先</li></ul>', 1, 156, 23, '2025-03-01 10:00:00', '2025-03-01 10:00:00', 0);
INSERT INTO `sys_job` VALUES (2, '前端开发工程师', 1, 8, 20, 35, '深圳', '全职', '本科', '1-3年', '<p>负责公司Web前端开发工作</p><ul><li>实现产品界面和交互</li><li>优化前端性能</li><li>参与技术选型</li></ul>', '<p>任职要求：</p><ul><li>熟练掌握Vue.js或React</li><li>熟悉HTML5、CSS3、JavaScript</li><li>了解前端工程化</li></ul>', 1, 234, 45, '2025-03-02 10:00:00', '2025-03-02 10:00:00', 0);
INSERT INTO `sys_job` VALUES (3, '算法工程师', 2, 9, 30, 55, '杭州', '全职', '硕士', '3-5年', '<p>负责推荐算法研发与优化</p><ul><li>设计推荐算法</li><li>优化模型效果</li><li>进行ABtest</li></ul>', '<p>任职要求：</p><ul><li>硕士及以上学历</li><li>精通机器学习算法</li><li>熟悉Python、TensorFlow</li><li>有推荐系统经验优先</li></ul>', 1, 189, 18, '2025-03-03 10:00:00', '2025-03-03 10:00:00', 0);
INSERT INTO `sys_job` VALUES (4, '产品经理', 2, 9, 25, 45, '杭州', '全职', '本科', '3-5年', '<p>负责产品规划与需求分析</p><ul><li>进行市场调研</li><li>撰写PRD文档</li><li>推动产品落地</li></ul>', '<p>任职要求：</p><ul><li>3年以上产品经验</li><li>具备数据分析能力</li><li>良好的沟通协调能力</li></ul>', 1, 167, 29, '2025-03-04 10:00:00', '2025-03-04 10:00:00', 0);
INSERT INTO `sys_job` VALUES (5, 'iOS开发工程师', 3, 10, 22, 40, '北京', '全职', '本科', '1-3年', '<p>负责iOS客户端开发</p><ul><li>实现App功能</li><li>优化应用性能</li><li>修复问题和bug</li></ul>', '<p>任职要求：</p><ul><li>熟练掌握Swift或Objective-C</li><li>熟悉iOS SDK</li><li>有上架App Store经验</li></ul>', 1, 198, 34, '2025-03-05 10:00:00', '2025-03-05 10:00:00', 0);
INSERT INTO `sys_job` VALUES (6, 'Android开发工程师', 3, 10, 22, 40, '北京', '全职', '本科', '1-3年', '<p>负责Android客户端开发</p><ul><li>实现App功能</li><li>优化应用性能</li><li>适配各种机型</li></ul>', '<p>任职要求：</p><ul><li>熟练掌握Java或Kotlin</li><li>熟悉Android SDK</li><li>有发布应用商店经验</li></ul>', 1, 176, 38, '2025-03-06 10:00:00', '2025-03-06 10:00:00', 0);
INSERT INTO `sys_job` VALUES (7, '测试工程师', 4, 11, 15, 28, '深圳', '全职', '本科', '1-3年', '<p>负责软件测试工作</p><ul><li>编写测试用例</li><li>执行功能测试</li><li>跟踪问题修复</li></ul>', '<p>任职要求：</p><ul><li>熟悉软件测试流程</li><li>掌握测试工具</li><li>细心负责</li></ul>', 1, 145, 26, '2025-03-07 10:00:00', '2025-03-07 10:00:00', 0);
INSERT INTO `sys_job` VALUES (8, 'UI设计师', 4, 11, 15, 30, '深圳', '全职', '本科', '1-3年', '<p>负责产品界面设计</p><ul><li>设计产品原型</li><li>制作视觉稿</li><li>输出设计规范</li></ul>', '<p>任职要求：</p><ul><li>熟练使用Figma、Sketch等工具</li><li>具备良好的审美能力</li><li>有作品集</li></ul>', 1, 223, 41, '2025-03-08 10:00:00', '2025-03-08 10:00:00', 0);
INSERT INTO `sys_job` VALUES (9, '数据分析师', 5, 12, 18, 32, '北京', '全职', '本科', '1-3年', '<p>负责业务数据分析</p><ul><li>进行数据挖掘</li><li>制作数据报表</li><li>提供业务建议</li></ul>', '<p>任职要求：</p><ul><li>熟练使用SQL</li><li>掌握Excel、Python</li><li>具备数据敏感度</li></ul>', 1, 134, 19, '2025-03-09 10:00:00', '2025-03-09 10:00:00', 0);
INSERT INTO `sys_job` VALUES (10, '运营专员', 5, 12, 12, 22, '北京', '全职', '本科', '1年以内', '<p>负责产品运营工作</p><ul><li>策划运营活动</li><li>管理用户社区</li><li>分析运营数据</li></ul>', '<p>任职要求：</p><ul><li>热爱互联网</li><li>文案功底好</li><li>有活动策划经验</li></ul>', 1, 268, 52, '2025-03-10 10:00:00', '2025-03-10 10:00:00', 0);
INSERT INTO `sys_job` VALUES (11, '后端开发工程师(Go)', 6, 13, 20, 38, '北京', '全职', '本科', '1-3年', '<p>负责后端服务开发</p><ul><li>开发API接口</li><li>优化服务性能</li><li>保障系统稳定</li></ul>', '<p>任职要求：</p><ul><li>熟练掌握Go语言</li><li>了解微服务架构</li><li>熟悉MySQL、Redis</li></ul>', 1, 187, 31, '2025-03-11 10:00:00', '2025-03-11 10:00:00', 0);
INSERT INTO `sys_job` VALUES (12, '游戏策划', 7, 14, 18, 35, '杭州', '全职', '本科', '1-3年', '<p>负责游戏玩法设计</p><ul><li>撰写策划文档</li><li>设计游戏系统</li><li>平衡游戏数值</li></ul>', '<p>任职要求：</p><ul><li>热爱游戏</li><li>有游戏策划经验</li><li>逻辑思维能力强</li></ul>', 1, 145, 22, '2025-03-12 10:00:00', '2025-03-12 10:00:00', 0);
INSERT INTO `sys_job` VALUES (13, 'Unity3D开发工程师', 7, 14, 20, 38, '杭州', '全职', '本科', '1-3年', '<p>负责游戏客户端开发</p><ul><li>实现游戏功能</li><li>优化游戏性能</li><li>适配多平台</li></ul>', '<p>任职要求：</p><ul><li>熟练掌握Unity3D</li><li>熟悉C#语言</li><li>有上线游戏经验优先</li></ul>', 1, 156, 27, '2025-03-13 10:00:00', '2025-03-13 10:00:00', 0);
INSERT INTO `sys_job` VALUES (14, '机器学习工程师', 8, 15, 28, 50, '北京', '全职', '硕士', '3-5年', '<p>负责AI模型研发</p><ul><li>训练深度学习模型</li><li>优化算法效果</li><li>部署模型服务</li></ul>', '<p>任职要求：</p><ul><li>硕士及以上学历</li><li>精通深度学习</li><li>熟悉PyTorch或TensorFlow</li><li>发表过论文优先</li></ul>', 1, 100, 12, '2025-03-14 10:00:00', '2025-03-14 10:00:00', 0);
INSERT INTO `sys_job` VALUES (15, 'NLP算法工程师', 8, 15, 30, 55, '北京', '全职', '硕士', '3-5年', '<p>负责自然语言处理算法研发</p><ul><li>研发NLP模型</li><li>优化模型效果</li><li>解决业务问题</li></ul>', '<p>任职要求：</p><ul><li>硕士及以上学历</li><li>精通NLP技术</li><li>熟悉Transformer等模型</li><li>有大模型经验优先</li></ul>', 1, 112, 15, '2025-03-15 10:00:00', '2025-03-15 10:00:00', 0);
INSERT INTO `sys_job` VALUES (16, '硬件工程师', 9, 8, 18, 32, '北京', '全职', '本科', '1-3年', '<p>负责硬件产品设计</p><ul><li>进行电路设计</li><li>调试硬件产品</li><li>解决技术问题</li></ul>', '<p>任职要求：</p><ul><li>电子相关专业</li><li>熟悉电路设计</li><li>有硬件开发经验</li></ul>', 1, 134, 19, '2025-03-16 10:00:00', '2025-03-16 10:00:00', 0);
INSERT INTO `sys_job` VALUES (17, '嵌入式开发工程师', 9, 8, 20, 35, '北京', '全职', '本科', '1-3年', '<p>负责嵌入式软件开发</p><ul><li>开发嵌入式程序</li><li>调试硬件接口</li><li>优化系统性能</li></ul>', '<p>任职要求：</p><ul><li>熟练掌握C/C++</li><li>熟悉嵌入式Linux</li><li>有实际项目经验</li></ul>', 1, 145, 23, '2025-03-17 10:00:00', '2025-03-17 10:00:00', 0);
INSERT INTO `sys_job` VALUES (18, '大数据开发工程师', 10, 9, 22, 40, '北京', '全职', '本科', '3-5年', '<p>负责大数据平台开发</p><ul><li>开发数据处理程序</li><li>优化数据pipeline</li><li>保障数据质量</li></ul>', '<p>任职要求：</p><ul><li>熟悉Hadoop、Spark</li><li>掌握Java或Scala</li><li>有大数据项目经验</li></ul>', 1, 168, 28, '2025-03-18 10:00:00', '2025-03-18 10:00:00', 0);
INSERT INTO `sys_job` VALUES (19, 'DevOps工程师', 10, 9, 20, 38, '北京', '全职', '本科', '3-5年', '<p>负责运维自动化建设</p><ul><li>搭建CI/CD pipeline</li><li>优化部署流程</li><li>保障系统稳定性</li></ul>', '<p>任职要求：</p><ul><li>熟悉Linux系统</li><li>掌握Docker、Kubernetes</li><li>有自动化运维经验</li></ul>', 1, 123, 17, '2025-03-19 10:00:00', '2025-03-19 10:00:00', 0);
INSERT INTO `sys_job` VALUES (20, '网络安全工程师', 1, 8, 22, 42, '深圳', '全职', '本科', '3-5年', '<p>负责网络安全防护</p><ul><li>进行安全评估</li><li>处理安全事件</li><li>制定安全策略</li></ul>', '<p>任职要求：</p><ul><li>熟悉网络安全技术</li><li>了解常见攻击手段</li><li>有安全项目经验</li></ul>', 1, 109, 14, '2025-03-20 10:00:00', '2025-03-20 10:00:00', 0);
INSERT INTO `sys_job` VALUES (21, '区块链开发工程师', 2, 9, 25, 45, '杭州', '全职', '本科', '3-5年', '<p>负责区块链系统开发</p><ul><li>开发智能合约</li><li>搭建区块链网络</li><li>优化系统性能</li></ul>', '<p>任职要求：</p><ul><li>熟悉区块链原理</li><li>掌握Solidity或Go</li><li>有区块链项目经验</li></ul>', 1, 87, 9, '2025-03-21 10:00:00', '2025-03-21 10:00:00', 0);
INSERT INTO `sys_job` VALUES (22, '视觉设计师', 6, 13, 18, 32, '北京', '全职', '本科', '1-3年', '<p>负责品牌视觉设计</p><ul><li>设计营销物料</li><li>制作品牌VI</li><li>输出设计规范</li></ul>', '<p>任职要求：</p><ul><li>美术相关专业</li><li>精通PS、AI等工具</li><li>有品牌设计经验</li></ul>', 1, 198, 36, '2025-03-22 10:00:00', '2025-03-22 10:00:00', 0);
INSERT INTO `sys_job` VALUES (23, '市场推广专员', 5, 12, 10, 18, '北京', '全职', '本科', '1年以内', '<p>负责市场推广工作</p><ul><li>策划推广活动</li><li>拓展推广渠道</li><li>分析推广效果</li></ul>', '<p>任职要求：</p><ul><li>市场营销相关专业</li><li>有推广经验优先</li><li>执行力强</li></ul>', 1, 245, 47, '2025-03-23 10:00:00', '2025-03-23 10:00:00', 0);
INSERT INTO `sys_job` VALUES (24, '商务拓展经理', 4, 11, 15, 30, '深圳', '全职', '本科', '3-5年', '<p>负责商务合作拓展</p><ul><li>寻找合作机会</li><li>洽谈商务合作</li><li>维护合作关系</li></ul>', '<p>任职要求：</p><ul><li>3年以上商务经验</li><li>优秀的沟通能力</li><li>有资源优先</li></ul>', 1, 167, 21, '2025-03-24 10:00:00', '2025-03-24 10:00:00', 0);
INSERT INTO `sys_job` VALUES (25, '财务专员', 3, 10, 8, 15, '北京', '全职', '本科', '1-3年', '<p>负责日常财务工作</p><ul><li>处理账务核算</li><li>编制财务报表</li><li>协助财务管理</li></ul>', '<p>任职要求：</p><ul><li>财务相关专业</li><li>熟悉财务软件</li><li>细心认真</li></ul>', 1, 134, 18, '2025-03-25 10:00:00', '2025-03-25 10:00:00', 0);
INSERT INTO `sys_job` VALUES (26, '人力资源专员', 7, 14, 8, 15, '杭州', '全职', '本科', '1-3年', '<p>负责招聘和员工关系</p><ul><li>发布招聘信息</li><li>筛选简历面试</li><li>办理入离职</li></ul>', '<p>任职要求：</p><ul><li>人力资源相关专业</li><li>熟悉招聘流程</li><li>沟通能力强</li></ul>', 1, 189, 32, '2025-03-26 10:00:00', '2025-03-26 10:00:00', 0);
INSERT INTO `sys_job` VALUES (27, '行政助理', 6, 13, 6, 12, '北京', '全职', '大专', '1年以内', '<p>负责日常行政工作</p><ul><li>接待来访人员</li><li>管理办公用品</li><li>协助行政事务</li></ul>', '<p>任职要求：</p><ul><li>大专及以上学历</li><li>工作细心负责</li><li>熟练使用办公软件</li></ul>', 1, 234, 44, '2025-03-27 10:00:00', '2025-03-27 10:00:00', 0);
INSERT INTO `sys_job` VALUES (28, '客服专员', 10, 9, 6, 12, '北京', '全职', '大专', '不限', '<p>负责客户服务工作</p><ul><li>解答客户问题</li><li>处理客户投诉</li><li>维护客户关系</li></ul>', '<p>任职要求：</p><ul><li>服务意识强</li><li>沟通能力好</li><li>有客服经验优先</li></ul>', 1, 298, 61, '2025-03-28 10:00:00', '2025-03-28 10:00:00', 0);
INSERT INTO `sys_job` VALUES (29, '前端实习生', 1, 8, 4, 8, '深圳', '实习', '本科', '应届生', '<p>协助前端开发工作</p><ul><li>学习前端技术</li><li>完成开发任务</li><li>参与项目实践</li></ul>', '<p>任职要求：</p><ul><li>计算机相关专业</li><li>了解HTML/CSS/JS</li><li>学习能力强</li></ul>', 1, 412, 89, '2025-03-29 10:00:00', '2025-03-29 10:00:00', 0);
INSERT INTO `sys_job` VALUES (30, 'Java实习生', 2, 9, 4, 8, '杭州', '实习', '本科', '应届生', '<p>协助后端开发工作</p><ul><li>学习Java技术</li><li>完成开发任务</li><li>积累项目经验</li></ul>', '<p>任职要求：</p><ul><li>计算机相关专业</li><li>了解Java基础</li><li>学习能力强</li></ul>', 1, 389, 77, '2025-03-30 10:00:00', '2025-03-30 10:00:00', 0);
INSERT INTO `sys_job` VALUES (31, '产品运营实习生', 3, 10, 3, 6, '北京', '实习', '本科', '应届生', '<p>协助产品运营工作</p><ul><li>学习运营知识</li><li>参与活动策划</li><li>分析运营数据</li></ul>', '<p>任职要求：</p><ul><li>对互联网感兴趣</li><li>文案能力好</li><li>积极主动</li></ul>', 3, 360, 71, '2025-03-31 10:00:00', '2026-08-12 10:41:13', 0);

-- ----------------------------
-- Table structure for sys_job_favorite
-- ----------------------------
DROP TABLE IF EXISTS `sys_job_favorite`;
CREATE TABLE `sys_job_favorite`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `job_id` bigint NOT NULL COMMENT '职位ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `deleted` int NOT NULL DEFAULT 0 COMMENT '是否删除 (0-未删除, 1-已删除)',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_job`(`user_id` ASC, `job_id` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_job_id`(`job_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 17 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '职位收藏表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_job_favorite
-- ----------------------------
INSERT INTO `sys_job_favorite` VALUES (1, 3, 1, '2025-03-01 13:00:00', 0);
INSERT INTO `sys_job_favorite` VALUES (2, 3, 3, '2025-03-03 13:00:00', 0);
INSERT INTO `sys_job_favorite` VALUES (3, 3, 11, '2025-03-11 13:00:00', 0);
INSERT INTO `sys_job_favorite` VALUES (4, 3, 14, '2025-03-14 13:00:00', 0);
INSERT INTO `sys_job_favorite` VALUES (5, 4, 2, '2025-03-02 13:30:00', 0);
INSERT INTO `sys_job_favorite` VALUES (6, 4, 5, '2025-03-05 13:30:00', 0);
INSERT INTO `sys_job_favorite` VALUES (7, 4, 10, '2025-03-10 13:30:00', 0);
INSERT INTO `sys_job_favorite` VALUES (8, 5, 2, '2025-03-02 14:00:00', 0);
INSERT INTO `sys_job_favorite` VALUES (9, 5, 6, '2025-03-06 14:00:00', 0);
INSERT INTO `sys_job_favorite` VALUES (10, 5, 11, '2025-03-11 14:00:00', 0);
INSERT INTO `sys_job_favorite` VALUES (11, 5, 16, '2025-03-16 14:00:00', 0);
INSERT INTO `sys_job_favorite` VALUES (12, 6, 4, '2025-03-04 14:30:00', 0);
INSERT INTO `sys_job_favorite` VALUES (13, 6, 9, '2025-03-09 14:30:00', 0);
INSERT INTO `sys_job_favorite` VALUES (14, 7, 8, '2025-03-08 15:00:00', 0);
INSERT INTO `sys_job_favorite` VALUES (15, 7, 22, '2025-03-22 15:00:00', 0);
INSERT INTO `sys_job_favorite` VALUES (16, 3, 31, '2026-08-11 15:21:07', 0);

-- ----------------------------
-- Table structure for sys_resume
-- ----------------------------
DROP TABLE IF EXISTS `sys_resume`;
CREATE TABLE `sys_resume`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '简历ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '姓名',
  `gender` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'U' COMMENT '性别',
  `age` int NULL DEFAULT NULL COMMENT '年龄',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '电话',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '邮箱',
  `avatar` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '头像URL或Base64数据',
  `job_intention` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '求职意向',
  `expected_salary` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '期望薪资',
  `education_experience` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '教育经历(JSON)',
  `work_experience` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '工作经历(JSON)',
  `project_experience` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '项目经历(JSON)',
  `skills` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '技能特长',
  `self_evaluation` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '自我评价',
  `is_default` int NOT NULL DEFAULT 0 COMMENT '是否默认简历 (0-否, 1-是)',
  `status` int NOT NULL DEFAULT 0 COMMENT '简历状态 (0-草稿, 1-已完成)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int NOT NULL DEFAULT 0 COMMENT '是否删除 (0-未删除, 1-已删除)',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_is_default`(`is_default` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '简历表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_resume
-- ----------------------------
INSERT INTO `sys_resume` VALUES (1, 3, '张三', 'M', 25, '13900000001', 'zhangsan@example.com', 'https://img2.baidu.com/it/u=3860474024,2448638288&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500', 'Java高级开发工程师', '25-35K', '[{\"school\":\"北京大学\",\"major\":\"计算机科学与技术\",\"degree\":\"本科\",\"startDate\":\"2016-09\",\"endDate\":\"2020-06\",\"gpa\":\"3.85/4.0\",\"rank\":\"5/120\",\"achievements\":\"国家奖学金（2次）、优秀毕业生、ACM-ICPC亚洲区域赛银奖、中国大学生服务外包创新创业大赛全国一等奖、蓝桥杯全国软件大赛Java组一等奖\",\"englishLevel\":\"CET-6: 580分、雅思: 7.0分\",\"courses\":\"数据结构与算法(95)、操作系统(92)、计算机网络(93)、数据库系统(96)、软件工程(94)\"}]', '[{\"company\":\"阿里巴巴集团\",\"position\":\"Java高级开发工程师\",\"startDate\":\"2022-07\",\"endDate\":\"2023-12\",\"location\":\"杭州\",\"description\":\"负责淘宝交易核心系统的架构设计与开发，参与多个核心项目的技术攻关。\",\"responsibilities\":\"1. 负责交易系统的架构优化，通过引入分布式缓存和消息队列，使系统TPS从8000提升至30000，响应时间降低60%；\\n2. 主导订单拆分服务的重构，采用领域驱动设计(DDD)思想，提升系统可维护性和扩展性；\\n3. 参与双十一大促技术保障，负责核心交易链路的性能优化和稳定性保障，成功支撑亿级流量；\\n4. 设计并实现分布式事务解决方案，基于Seata框架保证跨服务数据一致性，事务成功率达99.99%；\\n5. 负责新人技术培训和code review，制定团队开发规范，提升团队整体技术水平。\",\"achievements\":\"获得季度优秀员工（2次）、技术创新奖、双十一技术保障特别贡献奖\"},{\"company\":\"字节跳动\",\"position\":\"Java开发工程师\",\"startDate\":\"2020-07\",\"endDate\":\"2022-06\",\"location\":\"北京\",\"description\":\"负责今日头条内容推荐系统后端服务的开发与维护。\",\"responsibilities\":\"1. 参与内容推荐系统的开发，使用Spring Cloud微服务架构，日均处理推荐请求超5亿次；\\n2. 开发用户画像服务，基于Flink实时计算框架，实现用户行为数据的实时分析与标签更新；\\n3. 优化推荐接口性能，通过Redis缓存优化、SQL优化、异步化改造等手段，接口平均响应时间从200ms降至50ms；\\n4. 设计多级缓存架构，使用Redis、本地缓存实现热点数据缓存，缓存命中率达95%以上；\\n5. 开发ABtest实验平台，支持算法策略的灰度发布和效果评估。\",\"achievements\":\"推荐系统CTR提升25%，用户平均停留时长增加40%，日活用户增长30%。\"},{\"company\":\"某科技公司\",\"position\":\"Java开发工程师\",\"startDate\":\"2018-07\",\"endDate\":\"2020-06\",\"location\":\"上海\",\"description\":\"负责公司核心业务系统的开发与维护。\",\"responsibilities\":\"1. 参与系统的开发，使用Spring Boot框架，日均处理业务请求超1万次；\\n2. 开发用户管理服务，基于Spring Security框架，实现用户认证和授权；\\n3. 优化系统性能，通过缓存优化、SQL优化、异步化改造等手段，系统平均响应时间从500ms降至200ms；\\n4. 设计系统监控平台，使用Prometheus、Grafana实现系统监控和告警；\\n5. 开发CI/CD流程，使用Jenkins、Docker实现自动化部署和测试。\",\"achievements\":\"系统性能提升30%，用户满意度提升25%。\"}]', '[{\"name\":\"分布式电商交易平台\",\"role\":\"技术负责人\",\"startDate\":\"2022-03\",\"endDate\":\"2023-12\",\"techStack\":\"Spring Cloud、MyBatis-Plus、Redis、RocketMQ、Nacos、Sentinel、Seata、MySQL、Elasticsearch\",\"description\":\"项目背景：随着公司业务快速发展，单体架构已无法满足高并发、高可用的业务需求。项目目标是构建一个支持亿级用户、高并发、高可用的分布式电商交易平台。\",\"responsibilities\":\"1. 负责系统整体架构设计，采用Spring Cloud微服务架构，拆分为用户中心、商品中心、订单中心、支付中心、物流中心等15个核心服务；\\n2. 设计分布式事务解决方案，基于Seata实现TCC模式，保证订单、库存、支付等操作的数据一致性；\\n3. 设计高并发秒杀系统，采用Redis预减库存+RocketMQ异步下单+Canal数据同步机制，支撑10万+QPS；\\n4. 实现服务限流降级机制，使用Sentinel进行流量控制和熔断降级，保障系统稳定性；\\n5. 搭建分布式配置中心和服务注册中心，使用Nacos实现配置动态刷新和服务自动发现；\\n6. 设计商品搜索服务，基于Elasticsearch实现全文检索、多维度筛选、智能排序等功能。\",\"achievements\":\"系统上线后支撑日活用户500万+，日订单量100万+，双十一期间成功支撑峰值QPS达15万。系统可用性达99.99%，平均响应时间低于100ms。项目获得公司年度最佳项目奖。\"},{\"name\":\"智能推荐系统\",\"role\":\"后端开发\",\"startDate\":\"2021-03\",\"endDate\":\"2022-02\",\"techStack\":\"Spring Boot、Flink、Redis、Kafka、HBase、TensorFlow\",\"description\":\"基于深度学习的个性化内容推荐系统，实现千人千面的内容分发。\",\"responsibilities\":\"1. 开发用户行为采集服务，使用Kafka进行实时数据传输，日均采集用户行为数据10亿+条；\\n2. 实现特征工程模块，基于Flink流式计算，实时提取用户行为特征、内容特征等200+维度特征；\\n3. 开发推荐接口服务，对接算法团队的深度学习模型，实现毫秒级推荐响应；\\n4. 设计多级缓存架构，使用Redis、本地缓存实现热点数据缓存，缓存命中率达95%以上；\\n5. 开发ABtest实验平台，支持算法策略的灰度发布和效果评估。\",\"achievements\":\"推荐系统CTR提升25%，用户平均停留时长增加40%，日活用户增长30%。\"},{\"name\":\"微服务监控平台\",\"role\":\"核心开发\",\"startDate\":\"2020-09\",\"endDate\":\"2021-02\",\"techStack\":\"Spring Boot、Prometheus、Grafana、ELK、SkyWalking\",\"description\":\"为公司微服务体系构建完善的监控告警和日志分析平台。\",\"responsibilities\":\"1. 搭建Prometheus+Grafana监控体系，实现服务健康状态、JVM性能、接口QPS/RT等核心指标监控；\\n2. 集成SkyWalking链路追踪系统，实现分布式调用链可视化，快速定位性能瓶颈；\\n3. 搭建ELK日志分析平台，实现日志集中收集、实时分析和全文检索；\\n4. 开发告警规则引擎，支持多维度告警配置，接入钉钉、短信等多种告警渠道；\\n5. 设计系统性能看板，实时展示核心业务指标和系统运行状态。\",\"achievements\":\"监控平台覆盖公司所有微服务，故障发现时间从平均30分钟缩短至3分钟，MTTR降低70%。\"}]', '编程语言：Java(精通)、Python(熟练)、Go(了解)、SQL(精通)；\\n开发框架：Spring Boot(精通)、Spring Cloud(精通)、MyBatis/MyBatis-Plus(精通)、Spring Security(熟练)；\\n微服务技术：Nacos(精通)、Sentinel(精通)、Seata(精通)、Dubbo(熟练)、Gateway(精通)；\\n数据库：MySQL(精通)、Redis(精通)、MongoDB(熟练)、Elasticsearch(熟练)、HBase(了解)；\\n消息队列：RocketMQ(精通)、Kafka(熟练)、RabbitMQ(熟练)；\\n分布式：分布式事务(精通)、分布式锁(精通)、分布式缓存(精通)、服务注册与发现(精通)；\\n大数据：Flink(熟练)、Spark(了解)、ClickHouse(熟练)、Canal(熟练)；\\n容器技术：Docker(熟练)、Kubernetes(了解)；\\n监控运维：Prometheus(熟练)、Grafana(熟练)、SkyWalking(熟练)、ELK(熟练)；\\n版本管理：Git(精通)、SVN(熟练)、GitLab CI/CD(熟练)；\\n设计模式：熟悉常用设计模式，擅长运用设计模式解决实际问题；\\n架构能力：具备微服务架构设计能力，熟悉DDD领域驱动设计、高并发系统设计；\\n算法基础：熟悉常用数据结构和算法，LeetCode刷题500+道；\\n其他技能：Linux操作系统(熟练)、Nginx(熟练)、Maven/Gradle(精通)；\\n软技能：良好的代码规范、文档编写能力、团队协作能力、问题分析能力；\\n证书：通过阿里云ACP认证、软件设计师(中级)。', '本人性格开朗，积极向上，具有强烈的责任心和良好的团队协作精神。拥有5年Java后端开发经验，在分布式系统架构设计、高并发系统优化、微服务技术栈等方面积累了丰富的实战经验。\\n\\n在阿里巴巴工作期间，深度参与了淘宝交易核心系统的架构优化和技术创新，成功支撑双十一大促亿级流量，对高可用、高并发、高性能的系统设计有深刻理解。擅长系统性能调优，能够通过缓存优化、SQL优化、异步化改造等多种手段提升系统性能。\\n\\n技术功底扎实，熟练掌握Spring Boot、Spring Cloud等主流开发框架，对微服务架构有深入研究和实践。熟悉分布式事务、分布式锁、服务限流降级等分布式系统核心技术。具备良好的架构设计能力，能够独立完成复杂系统的架构设计和技术选型。\\n\\n热爱技术，保持持续学习的习惯，关注行业前沿技术动态。工作中注重代码质量，坚持编写高质量、可维护的代码。具备良好的问题分析和解决能力，能够快速定位并解决复杂的技术问题。\\n\\n善于团队协作和技术分享，在团队中起到技术引领作用。能够独立负责核心模块的开发，也能够带领小团队完成项目目标。有较强的抗压能力，能够在高压环境下保持高效工作。\\n\\n职业规划明确，希望在技术架构方向持续深耕，成长为优秀的架构师。寻求一个能够发挥技术专长、持续成长的平台，期待加入有技术追求的团队，共同创造价值。', 1, 1, '2025-02-01 10:00:00', '2025-02-01 10:00:00', 0);
INSERT INTO `sys_resume` VALUES (2, 4, '李明轩', 'M', 23, '15012345678', 'limingxuan@163.com', 'https://img2.baidu.com/it/u=1167210865,82153054&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500', '前端开发工程师', '12-18K', '[{\"school\":\"清华大学\",\"major\":\"软件工程\",\"degree\":\"本科\",\"startDate\":\"2021-09-01\",\"endDate\":\"2025-06-01\"}]', '[]', '[{\"name\":\"智慧校园综合管理平台\",\"role\":\"前端负责人\",\"startDate\":\"2024-03-01\",\"endDate\":\"2025-01-01\",\"description\":\"针对高校信息化管理需求，设计开发一套涵盖教务管理、学生服务、资源预约、数据分析的综合管理平台，服务全校3万+师生。\"}]', '编程语言：JavaScript/TypeScript(精通)、HTML5/CSS3(精通)、Python(熟练)；前端框架：Vue3(精通)、React(熟练)、小程序开发(熟练)；状态管理：Pinia(精通)、Vuex(精通)；UI框架：Element Plus(精通)、Ant Design(熟练)、TailwindCSS(熟练)；构建工具：Vite(精通)、Webpack(熟练)；可视化：ECharts(精通)、D3.js(熟练)；版本控制：Git(精通)；证书：软件设计师(中级)。', '本人是清华大学软件工程专业应届毕业生，在校期间成绩优异，专业排名前10%，获得国家励志奖学金2次。具有扎实的前端开发基础，精通Vue3、React等主流前端框架，熟悉TypeScript开发。在校期间主导开发了智慧校园管理平台，积累了丰富的项目经验。热爱技术，在GitHub上有多个开源项目。具有良好的团队协作能力和沟通能力，在校期间担任学生会技术部部长。职业规划清晰，希望在前端开发领域深耕，成长为优秀的前端工程师。', 1, 1, '2025-02-05 11:00:00', '2026-08-12 11:49:04', 0);
INSERT INTO `sys_resume` VALUES (3, 5, '王雨萱', 'F', 27, '13887654321', 'wangyuxuan@qq.com', 'https://img0.baidu.com/it/u=3621150585,625032093&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500', '前端开发工程师', '20-30K', '[{\"school\":\"浙江大学\",\"major\":\"软件工程\",\"degree\":\"本科\",\"startDate\":\"2015-09\",\"endDate\":\"2019-06\",\"gpa\":\"3.72/4.0\",\"rank\":\"20/150\",\"achievements\":\"校级优秀毕业生、浙江省大学生程序设计竞赛银奖\",\"englishLevel\":\"CET-4: 560分、CET-6: 510分\",\"courses\":\"Web应用开发(94)、软件工程(91)、数据库原理(90)\"}]', '[{\"company\":\"网易杭州\",\"position\":\"前端开发工程师\",\"startDate\":\"2019-07\",\"endDate\":\"2022-06\",\"location\":\"杭州\",\"description\":\"负责网易云音乐Web端核心功能开发与维护。\",\"responsibilities\":\"1. 负责网易云音乐播放器核心模块开发，日均服务用户500万+；2. 参与音乐社区功能开发；3. 优化首页加载性能，首屏加载时间降低50%。\",\"achievements\":\"获得年度优秀员工、技术创新奖。\"},{\"company\":\"阿里巴巴\",\"position\":\"高级前端工程师\",\"startDate\":\"2022-07\",\"endDate\":\"至今\",\"location\":\"杭州\",\"description\":\"负责淘宝商家后台前端架构设计与核心功能开发。\",\"responsibilities\":\"1. 负责商家后台前端架构升级，从Vue2迁移至Vue3；2. 设计并实现微前端架构；3. 开发数据分析可视化模块。\",\"achievements\":\"晋升为P6高级工程师。\"}]', '[{\"name\":\"商家数据分析平台\",\"role\":\"前端负责人\",\"startDate\":\"2023-01\",\"endDate\":\"2023-12\",\"techStack\":\"Vue3、TypeScript、ECharts、Element Plus\",\"description\":\"为淘宝商家提供全方位的数据分析服务，包括销售分析、流量分析、用户画像等功能。\",\"responsibilities\":\"1. 负责前端整体架构设计；2. 设计数据可视化组件库，封装20+图表组件；3. 实现大数据量表格渲染优化，支持10万+行数据流畅展示。\",\"achievements\":\"平台上线后服务商家100万+，日均PV 500万+。\"}]', '编程语言：JavaScript/TypeScript(精通)、HTML5/CSS3(精通)、Node.js(熟练)；前端框架：Vue2/Vue3(精通)、React(熟练)、Nuxt.js(熟练)；状态管理：Vuex/Pinia(精通)、Redux(熟练)；UI框架：Element Plus(精通)、Ant Design Vue(熟练)、TailwindCSS(精通)；构建工具：Vite(精通)、Webpack(精通)；可视化：ECharts(精通)、D3.js(熟练)；微前端：qiankun(精通)；测试：Jest(熟练)、Vitest(熟练)；监控：阿里云ARMS(熟练)、Sentry(熟练)。', '本人拥有5年前端开发经验，先后在网易、阿里巴巴等一线互联网公司工作，积累了丰富的大型项目开发经验。精通Vue全家桶，熟悉React生态，对前端工程化有深入理解和实践。在阿里巴巴工作期间，主导了商家后台的前端架构升级和微前端改造，具备良好的架构设计能力。擅长数据可视化开发，熟练使用ECharts、D3.js等可视化库。注重代码质量和开发效率，主导搭建了团队的前端组件库和开发规范。', 1, 1, '2025-02-10 12:00:00', '2025-02-10 12:00:00', 0);
INSERT INTO `sys_resume` VALUES (4, 6, '赵子涵', 'M', 26, '13698765432', 'zhaozihan@outlook.com', 'https://img1.baidu.com/it/u=3846716704,2766467650&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500', '产品经理', '18-28K', '[{\"school\":\"复旦大学\",\"major\":\"市场营销\",\"degree\":\"本科\",\"startDate\":\"2016-09\",\"endDate\":\"2020-06\",\"gpa\":\"3.65/4.0\",\"rank\":\"25/160\",\"achievements\":\"校级优秀学生、复旦大学商业计划大赛一等奖\",\"englishLevel\":\"CET-4: 590分、CET-6: 550分\",\"courses\":\"市场营销学(95)、消费者行为学(93)、数据分析(91)、产品管理(94)\"}]', '[{\"company\":\"美团\",\"position\":\"产品助理\",\"startDate\":\"2020-07\",\"endDate\":\"2022-06\",\"location\":\"北京\",\"description\":\"负责美团外卖商家端产品的需求分析和功能设计。\",\"responsibilities\":\"1. 负责商家端订单管理模块的需求分析和原型设计；2. 参与商家营销工具的产品设计；3. 进行用户调研和数据分析。\",\"achievements\":\"主导的订单管理优化项目获得部门最佳实践奖。\"},{\"company\":\"字节跳动\",\"position\":\"产品经理\",\"startDate\":\"2022-07\",\"endDate\":\"至今\",\"location\":\"北京\",\"description\":\"负责抖音电商商家后台产品规划和设计。\",\"responsibilities\":\"1. 负责商家后台数据分析模块的产品规划；2. 主导商家直播工具的产品设计，DAU提升30%；3. 与算法团队协作，设计智能推荐功能。\",\"achievements\":\"主导的直播工具项目获得BU级创新奖。\"}]', '[{\"name\":\"商家智能运营助手\",\"role\":\"产品负责人\",\"startDate\":\"2023-06\",\"endDate\":\"2024-03\",\"techStack\":\"产品设计、数据分析、用户研究、AI应用\",\"description\":\"为抖音电商商家提供智能化运营工具，通过AI技术帮助商家提升运营效率和销售业绩。\",\"responsibilities\":\"1. 负责产品整体规划，设计智能选品、智能定价、智能营销等核心功能；2. 与算法团队协作，定义AI模型的输入输出；3. 进行用户调研和数据分析，验证产品假设。\",\"achievements\":\"产品上线后服务商家50万+，商家GMV平均提升20%，获得公司年度最佳产品奖。\"}]', '产品技能：需求分析(精通)、产品规划(精通)、PRD编写(精通)、原型设计(精通)、用户研究(精通)；数据分析：SQL(熟练)、Excel(精通)、数据可视化(熟练)；设计工具：Axure(精通)、Figma(熟练)、Sketch(熟练)；项目管理：敏捷开发(熟练)、Scrum(熟练)、JIRA(熟练)；其他技能：AB测试(熟练)、用户画像(熟练)、竞品分析(精通)。', '本人拥有4年互联网产品经理经验，先后在美团、字节跳动等一线互联网公司工作，专注于电商和商家端产品领域。具有扎实的产品基本功，擅长需求分析、产品规划、PRD编写和原型设计。在字节跳动工作期间，主导了多个重点产品项目，具备从0到1的产品规划能力。注重数据驱动的产品决策，熟练使用SQL进行数据分析。具备优秀的跨团队协作能力，能够与开发、设计、运营等角色高效协作。', 1, 1, '2025-02-15 13:00:00', '2025-02-15 13:00:00', 0);
INSERT INTO `sys_resume` VALUES (5, 7, '孙艺琳', 'F', 24, '13512348765', 'sunyilin@gmail.com', 'https://img2.baidu.com/it/u=636544042,2720245012&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500', 'UI设计师', '12-20K', '[{\"school\":\"中央美术学院\",\"major\":\"视觉传达设计\",\"degree\":\"本科\",\"startDate\":\"2018-09\",\"endDate\":\"2022-06\",\"gpa\":\"3.82/4.0\",\"rank\":\"8/120\",\"achievements\":\"国家奖学金、校级优秀毕业设计、全国大学生广告艺术大赛一等奖、站酷推荐设计师\",\"englishLevel\":\"CET-4: 550分、CET-6: 480分\",\"courses\":\"视觉传达设计(96)、用户界面设计(95)、交互设计(94)、品牌设计(93)\"}]', '[{\"company\":\"腾讯\",\"position\":\"UI设计师\",\"startDate\":\"2022-07\",\"endDate\":\"至今\",\"location\":\"深圳\",\"description\":\"负责腾讯视频移动端和Web端的UI设计工作。\",\"responsibilities\":\"1. 负责腾讯视频App核心页面的UI设计，服务用户5亿+；2. 参与设计系统建设，制定设计规范和组件库；3. 与产品、开发团队紧密协作，确保设计方案的高质量落地。\",\"achievements\":\"主导的播放页改版项目获得部门设计创新奖，用户满意度提升20%。\"}]', '[{\"name\":\"腾讯视频播放页改版\",\"role\":\"主设计师\",\"startDate\":\"2023-03\",\"endDate\":\"2023-09\",\"techStack\":\"Figma、Principle、After Effects、Lottie\",\"description\":\"针对用户反馈和数据分析，对腾讯视频播放页进行全面改版，提升用户观看体验和互动率。\",\"responsibilities\":\"1. 进行竞品分析和用户调研，输出设计策略和方向；2. 负责播放页整体视觉设计；3. 设计播放页动效方案；4. 与开发团队协作，确保还原度。\",\"achievements\":\"改版后播放页停留时长提升15%，用户互动率提升25%，获得部门设计创新奖。\"}]', '设计工具：Figma(精通)、Sketch(精通)、Photoshop(精通)、Illustrator(精通)、After Effects(熟练)、Principle(熟练)；设计技能：UI设计(精通)、交互设计(熟练)、动效设计(熟练)、设计系统(熟练)、品牌设计(熟练)；前端基础：HTML/CSS(了解)、响应式设计(熟练)；协作工具：蓝湖(精通)、Zeplin(熟练)。', '本人是中央美术学院视觉传达设计专业毕业，在校期间成绩优异，获得国家奖学金，毕业设计获得校级优秀。拥有2年UI设计经验，目前在腾讯视频担任UI设计师。具有扎实的设计基本功，精通Figma、Sketch、PS、AI等设计工具，熟悉动效设计和设计系统建设。在腾讯工作期间，主导了播放页改版项目，获得部门设计创新奖。注重用户体验，善于通过用户调研和数据分析优化设计方案。', 1, 1, '2025-02-20 14:00:00', '2025-02-20 14:00:00', 0);
INSERT INTO `sys_resume` VALUES (6, 3, '张三', 'M', 25, '13900000001', 'zhangsan@example.com', 'https://img2.baidu.com/it/u=3860474024,2448638288&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500', '全栈工程师', '30-40K', '[{\"school\":\"北京大学\",\"major\":\"计算机科学与技术\",\"degree\":\"本科\",\"startDate\":\"2016-09\",\"endDate\":\"2020-06\",\"gpa\":\"3.85/4.0\",\"rank\":\"5/120\",\"achievements\":\"国家奖学金（2次）、优秀毕业生\",\"englishLevel\":\"CET-6: 580分\",\"courses\":\"数据结构与算法(95)、操作系统(92)、计算机网络(93)\"}]', '[{\"company\":\"某互联网公司\",\"position\":\"Java开发工程师\",\"startDate\":\"2020-07\",\"endDate\":\"2023-12\",\"location\":\"北京\",\"description\":\"负责公司核心业务系统开发\",\"responsibilities\":\"1. 负责核心业务系统的开发和维护；2. 参与系统架构设计和技术选型；3. 进行代码审查和技术培训。\",\"achievements\":\"获得年度优秀员工。\"}]', '[{\"name\":\"微服务架构改造\",\"role\":\"技术负责人\",\"startDate\":\"2022-01\",\"endDate\":\"2023-06\",\"techStack\":\"Spring Cloud、Docker、Kubernetes、MySQL、Redis\",\"description\":\"主导公司单体应用向微服务架构迁移\",\"responsibilities\":\"1. 负责微服务架构设计；2. 拆分核心服务模块；3. 搭建CI/CD流水线。\",\"achievements\":\"系统性能提升50%，部署效率提升80%。\"}]', 'Java、Spring Boot、Spring Cloud、Vue.js、MySQL、Redis、Docker、Kubernetes、微服务架构、全栈开发', '全栈开发经验，既能做后端也能做前端，有架构设计经验，热爱技术，追求卓越。在技术方面有较强的学习能力和实践能力，能够快速掌握新技术并应用到实际项目中。', 0, 1, '2025-02-22 10:00:00', '2025-02-22 10:00:00', 0);
INSERT INTO `sys_resume` VALUES (7, 4, '李明轩', 'M', 23, '15012345678', 'limingxuan@163.com', 'https://img2.baidu.com/it/u=1167210865,82153054&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500', '全栈工程师', '15-25K', '[{\"school\":\"清华大学\",\"major\":\"软件工程\",\"degree\":\"本科\",\"startDate\":\"2021-09\",\"endDate\":\"2025-06\",\"gpa\":\"3.78/4.0\",\"rank\":\"15/180\",\"achievements\":\"国家励志奖学金（2次）\",\"englishLevel\":\"CET-6: 520分\",\"courses\":\"软件工程(93)、数据结构(92)、Web开发(96)\"}]', '[]', '[{\"name\":\"在线教育平台\",\"role\":\"独立开发\",\"startDate\":\"2024-09\",\"endDate\":\"2025-06\",\"techStack\":\"Spring Boot、Vue.js、MySQL、Redis\",\"description\":\"使用Spring Boot和Vue开发在线教育平台\",\"responsibilities\":\"1. 负责前后端全栈开发；2. 设计数据库架构；3. 实现视频播放和在线考试功能。\",\"achievements\":\"项目获得优秀毕业设计。\"}]', 'Java、Spring Boot、Vue.js、MySQL、Redis、前后端全栈开发、Git', '应届毕业生，全栈开发能力，有完整的项目经验，学习能力强，热爱编程。在校期间积极参与各类编程竞赛和项目实践，具备良好的编程基础和解决问题的能力。', 0, 1, '2025-02-23 11:00:00', '2025-02-23 11:00:00', 0);
INSERT INTO `sys_resume` VALUES (8, 5, '王雨萱', 'F', 27, '13887654321', 'wangyuxuan@qq.com', 'https://img0.baidu.com/it/u=3621150585,625032093&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500', '前端架构师', '35-50K', '[{\"school\":\"浙江大学\",\"major\":\"软件工程\",\"degree\":\"本科\",\"startDate\":\"2015-09\",\"endDate\":\"2019-06\",\"gpa\":\"3.72/4.0\",\"rank\":\"20/150\",\"achievements\":\"校级优秀毕业生\",\"englishLevel\":\"CET-6: 510分\",\"courses\":\"Web应用开发(94)、软件工程(91)\"}]', '[{\"company\":\"网易杭州\",\"position\":\"前端开发工程师\",\"startDate\":\"2019-07\",\"endDate\":\"2022-06\",\"location\":\"杭州\",\"description\":\"负责网易云音乐Web端核心功能开发\",\"responsibilities\":\"1. 负责播放器核心模块开发；2. 优化首页加载性能。\",\"achievements\":\"获得年度优秀员工。\"},{\"company\":\"阿里巴巴\",\"position\":\"高级前端工程师\",\"startDate\":\"2022-07\",\"endDate\":\"至今\",\"location\":\"杭州\",\"description\":\"负责淘宝商家后台前端架构设计\",\"responsibilities\":\"1. 负责前端架构升级；2. 设计微前端架构。\",\"achievements\":\"晋升为P6高级工程师。\"}]', '[{\"name\":\"前端工程化体系建设\",\"role\":\"架构师\",\"startDate\":\"2024-03\",\"endDate\":\"2025-01\",\"techStack\":\"Vue3、TypeScript、Vite、微前端\",\"description\":\"搭建公司前端工程化体系，提升开发效率30%\",\"responsibilities\":\"1. 设计前端架构规范；2. 搭建组件库和脚手架；3. 建立代码规范和CI/CD流程。\",\"achievements\":\"开发效率提升30%，代码质量显著提升。\"}]', 'Vue.js、React、TypeScript、Webpack、Vite、前端架构、性能优化、微前端、qiankun', '前端架构师，精通前端技术栈，有前端工程化和性能优化经验，技术视野广阔。在阿里巴巴工作期间，主导了多个重要项目的前端架构设计和优化工作。', 0, 1, '2025-02-24 12:00:00', '2025-02-24 12:00:00', 0);
INSERT INTO `sys_resume` VALUES (9, 6, '赵子涵', 'M', 26, '13698765432', 'zhaozihan@outlook.com', 'https://img1.baidu.com/it/u=3846716704,2766467650&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500', '高级产品经理', '25-40K', '[{\"school\":\"复旦大学\",\"major\":\"市场营销\",\"degree\":\"本科\",\"startDate\":\"2016-09\",\"endDate\":\"2020-06\",\"gpa\":\"3.65/4.0\",\"rank\":\"25/160\",\"achievements\":\"校级优秀学生\",\"englishLevel\":\"CET-6: 550分\",\"courses\":\"市场营销学(95)、产品管理(94)\"},{\"school\":\"北京大学\",\"major\":\"工商管理\",\"degree\":\"硕士\",\"startDate\":\"2020-09\",\"endDate\":\"2022-06\",\"gpa\":\"3.70/4.0\",\"achievements\":\"研究生优秀奖学金\"}]', '[{\"company\":\"美团\",\"position\":\"产品助理\",\"startDate\":\"2020-07\",\"endDate\":\"2022-06\",\"location\":\"北京\",\"description\":\"负责美团外卖商家端产品\",\"responsibilities\":\"1. 负责需求分析和原型设计；2. 进行用户调研和数据分析。\",\"achievements\":\"获得部门最佳实践奖。\"},{\"company\":\"字节跳动\",\"position\":\"产品经理\",\"startDate\":\"2022-07\",\"endDate\":\"至今\",\"location\":\"北京\",\"description\":\"负责抖音电商商家后台产品\",\"responsibilities\":\"1. 负责产品规划和设计；2. 主导直播工具产品。\",\"achievements\":\"获得BU级创新奖。\"}]', '[{\"name\":\"智能推荐系统\",\"role\":\"产品负责人\",\"startDate\":\"2022-09\",\"endDate\":\"2023-06\",\"techStack\":\"产品设计、数据分析、AI应用\",\"description\":\"设计并落地智能推荐系统，提升GMV 15%\",\"responsibilities\":\"1. 负责产品规划；2. 与算法团队协作；3. 进行数据分析和效果评估。\",\"achievements\":\"GMV提升15%，获得年度最佳产品奖。\"}]', '产品规划、需求分析、数据驱动、用户研究、AB测试、产品运营、Axure、Figma、SQL', '资深产品经理，擅长数据驱动的产品决策，有成功的0-1产品经验，战略思维强。在字节跳动工作期间，主导了多个重点产品项目，具备优秀的产品规划和执行能力。', 0, 1, '2025-02-25 13:00:00', '2025-02-25 13:00:00', 0);
INSERT INTO `sys_resume` VALUES (10, 7, '孙艺琳', 'F', 24, '13512348765', 'sunyilin@gmail.com', 'https://img2.baidu.com/it/u=636544042,2720245012&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500', '交互设计师', '15-25K', '[{\"school\":\"中央美术学院\",\"major\":\"视觉传达设计\",\"degree\":\"本科\",\"startDate\":\"2018-09\",\"endDate\":\"2022-06\",\"gpa\":\"3.82/4.0\",\"rank\":\"8/120\",\"achievements\":\"国家奖学金、校级优秀毕业设计、全国大学生广告艺术大赛一等奖\",\"englishLevel\":\"CET-6: 480分\",\"courses\":\"视觉传达设计(96)、用户界面设计(95)、交互设计(94)\"}]', '[{\"company\":\"腾讯\",\"position\":\"UI设计师\",\"startDate\":\"2022-07\",\"endDate\":\"至今\",\"location\":\"深圳\",\"description\":\"负责腾讯视频移动端和Web端的UI设计\",\"responsibilities\":\"1. 负责核心页面UI设计；2. 参与设计系统建设；3. 与产品、开发团队协作。\",\"achievements\":\"获得部门设计创新奖。\"}]', '[{\"name\":\"企业级SaaS产品设计\",\"role\":\"交互设计师\",\"startDate\":\"2024-06\",\"endDate\":\"2025-01\",\"techStack\":\"Figma、Sketch、Axure、设计系统\",\"description\":\"负责企业级SaaS产品的交互设计，获客户好评\",\"responsibilities\":\"1. 负责产品交互设计；2. 制定设计规范；3. 与开发团队协作确保还原度。\",\"achievements\":\"客户满意度提升25%。\"}]', 'Figma、Sketch、Axure、用户体验设计、交互设计、设计系统、Photoshop、Illustrator、After Effects', '交互设计师，既懂视觉又懂交互，注重用户体验，有B端产品设计经验。在腾讯工作期间，主导了多个重要项目的设计工作，获得部门设计创新奖。', 0, 1, '2025-02-26 14:00:00', '2025-02-26 14:00:00', 0);

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户名',
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户昵称',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '密码',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '邮箱',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '手机号',
  `gender` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'U' COMMENT '性别 (M-男, F-女, U-未知)',
  `age` int NULL DEFAULT NULL COMMENT '年龄',
  `bio` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '个人简介',
  `avatar` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '头像URL或Base64数据',
  `role` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'jobseeker' COMMENT '用户角色 (admin-管理员, jobseeker-求职者, recruiter-招聘者)',
  `company_id` bigint NULL DEFAULT NULL COMMENT '所属企业ID (仅recruiter角色需要)',
  `status` int NOT NULL DEFAULT 1 COMMENT '账户状态 (1-启用, 0-禁用)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int NOT NULL DEFAULT 0 COMMENT '是否删除 (0-未删除, 1-已删除)',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_username`(`username` ASC) USING BTREE,
  UNIQUE INDEX `uk_email`(`email` ASC) USING BTREE,
  INDEX `idx_role`(`role` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_company_id`(`company_id` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 16 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user
-- ----------------------------
INSERT INTO `sys_user` VALUES (1, 'admin', '系统管理员', '$2a$10$1O1b0TQqvWcoOfsW831VWOF1g5s3.Fl1Wi6k41z8L/EbL691yFXhC', 'admin@jobhunthub.com', '13800000000', 'M', 30, NULL, 'https://img0.baidu.com/it/u=891437600,1120368072&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500', 'admin', NULL, 1, '2025-01-01 10:00:00', '2025-01-01 10:00:00', 0);
INSERT INTO `sys_user` VALUES (2, 'admin2', '超级管理员', '$2a$10$1O1b0TQqvWcoOfsW831VWOF1g5s3.Fl1Wi6k41z8L/EbL691yFXhC', 'admin2@jobhunthub.com', '13800000001', 'F', 28, NULL, 'https://img0.baidu.com/it/u=4175757053,375362868&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500', 'admin', NULL, 1, '2025-01-01 10:00:00', '2025-01-01 10:00:00', 0);
INSERT INTO `sys_user` VALUES (3, 'zhangsan_dev', '张三', '$2a$10$1O1b0TQqvWcoOfsW831VWOF1g5s3.Fl1Wi6k41z8L/EbL691yFXhC', 'zhangsan_dev@gmail.com', '13900000001', 'M', 25, '5年Java开发经验，熟悉Spring全家桶', 'https://img2.baidu.com/it/u=3860474024,2448638288&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500', 'jobseeker', NULL, 1, '2025-02-01 09:00:00', '2025-02-01 09:00:00', 0);
INSERT INTO `sys_user` VALUES (4, 'Mingxuan_L', '李明轩', '$2a$10$1O1b0TQqvWcoOfsW831VWOF1g5s3.Fl1Wi6k41z8L/EbL691yFXhC', 'limingxuan@163.com', '13900000002', 'M', 23, '应届毕业生，计算机专业，热爱编程', 'https://img2.baidu.com/it/u=1167210865,82153054&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500', 'jobseeker', NULL, 1, '2025-02-05 10:00:00', '2026-08-12 11:41:51', 0);
INSERT INTO `sys_user` VALUES (5, 'Yuxuan_W', '王雨萱', '$2a$10$1O1b0TQqvWcoOfsW831VWOF1g5s3.Fl1Wi6k41z8L/EbL691yFXhC', 'wangyuxuan@qq.com', '13900000003', 'F', 27, '3年前端开发经验，精通Vue和React', 'https://img0.baidu.com/it/u=3621150585,625032093&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500', 'jobseeker', NULL, 1, '2025-02-10 11:00:00', '2025-02-10 11:00:00', 0);
INSERT INTO `sys_user` VALUES (6, 'Zihan_Zhao', '赵子涵', '$2a$10$1O1b0TQqvWcoOfsW831VWOF1g5s3.Fl1Wi6k41z8L/EbL691yFXhC', 'zhaozihan@outlook.com', '13900000004', 'M', 26, '2年产品经理经验，擅长用户需求分析', 'https://img1.baidu.com/it/u=3846716704,2766467650&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500', 'jobseeker', NULL, 1, '2025-02-15 12:00:00', '2025-02-15 12:00:00', 0);
INSERT INTO `sys_user` VALUES (7, 'Yilin_Sun', '孙艺琳', '$2a$10$1O1b0TQqvWcoOfsW831VWOF1g5s3.Fl1Wi6k41z8L/EbL691yFXhC', 'sunyilin@gmail.com', '13900000005', 'F', 24, '1年UI设计经验，作品集丰富', 'https://img2.baidu.com/it/u=636544042,2720245012&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500', 'jobseeker', NULL, 1, '2025-02-20 13:00:00', '2025-02-20 13:00:00', 0);
INSERT INTO `sys_user` VALUES (8, 'hr_zhang_feixun', '张婷婷', '$2a$10$1O1b0TQqvWcoOfsW831VWOF1g5s3.Fl1Wi6k41z8L/EbL691yFXhC', 'zhangtt@feixun.com', '13800001001', 'F', 32, '飞讯科技人力资源部招聘经理，8年HR经验', 'https://img1.baidu.com/it/u=3603924738,273921639&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500', 'recruiter', 1, 1, '2025-01-15 10:00:00', '2025-01-15 10:00:00', 0);
INSERT INTO `sys_user` VALUES (9, 'hr_li_yunshang', '李明辉', '$2a$10$1O1b0TQqvWcoOfsW831VWOF1g5s3.Fl1Wi6k41z8L/EbL691yFXhC', 'liminghui@yunshang.com', '13800001002', 'M', 35, '云商集团高级招聘主管，负责技术人才引进，10年HR经验', 'https://img2.baidu.com/it/u=3834999458,3821840406&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500', 'recruiter', 2, 1, '2025-01-20 10:00:00', '2025-01-20 10:00:00', 0);
INSERT INTO `sys_user` VALUES (10, 'hr_wang_zhijie', '王晓燕', '$2a$10$1O1b0TQqvWcoOfsW831VWOF1g5s3.Fl1Wi6k41z8L/EbL691yFXhC', 'wangxy@zhijie.com', '13800001003', 'F', 30, '智节科技人力资源部招聘专员，负责校园招聘，5年HR经验', 'https://img1.baidu.com/it/u=3368045019,2047878901&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500', 'recruiter', 3, 1, '2025-01-25 10:00:00', '2025-01-25 10:00:00', 0);
INSERT INTO `sys_user` VALUES (11, 'hr_zhao_xinghui', '赵建国', '$2a$10$1O1b0TQqvWcoOfsW831VWOF1g5s3.Fl1Wi6k41z8L/EbL691yFXhC', 'zhaojg@xinghui.com', '13800001004', 'M', 33, '星辉技术人力资源部副经理，负责研发人才招聘，7年HR经验', 'https://img2.baidu.com/it/u=2120844595,1211851230&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500', 'recruiter', 4, 1, '2025-02-01 10:00:00', '2025-02-01 10:00:00', 0);
INSERT INTO `sys_user` VALUES (12, 'hr_qian_souzhi', '钱思琪', '$2a$10$1O1b0TQqvWcoOfsW831VWOF1g5s3.Fl1Wi6k41z8L/EbL691yFXhC', 'qiansq@souzhi.com', '13800001005', 'F', 29, '搜智在线人力资源部HRBP，负责产品部门人才招聘，4年HR经验', 'https://img1.baidu.com/it/u=723103864,2877421529&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500', 'recruiter', 5, 1, '2025-02-05 10:00:00', '2025-02-05 10:00:00', 0);
INSERT INTO `sys_user` VALUES (13, 'hr_sun_lexiang', '孙浩然', '$2a$10$1O1b0TQqvWcoOfsW831VWOF1g5s3.Fl1Wi6k41z8L/EbL691yFXhC', 'sunhr@lexiang.com', '13800001006', 'M', 31, '乐享生活人力资源部招聘主管，负责市场营销人才招聘，6年HR经验', 'https://img2.baidu.com/it/u=1301878666,3522822377&fm=253&fmt=auto&app=120&f=JPEG?w=800&h=800', 'recruiter', 6, 1, '2025-02-10 10:00:00', '2025-02-10 10:00:00', 0);
INSERT INTO `sys_user` VALUES (14, 'hr_zhou_yunyou', '周雅琪', '$2a$10$1O1b0TQqvWcoOfsW831VWOF1g5s3.Fl1Wi6k41z8L/EbL691yFXhC', 'zhouyq@yunyou.com', '13800001007', 'F', 28, '云游公司人力资源部初级招聘专员，负责游戏设计师招聘，3年HR经验', 'https://img0.baidu.com/it/u=61445774,3060630866&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500', 'recruiter', 7, 1, '2025-02-15 10:00:00', '2025-02-15 10:00:00', 0);
INSERT INTO `sys_user` VALUES (15, 'hr_zheng_xunda', '郑伟强', '$2a$10$1O1b0TQqvWcoOfsW831VWOF1g5s3.Fl1Wi6k41z8L/EbL691yFXhC', 'zhengwq@xunda.com', '13800001008', 'M', 34, '迅达集团人力资源部高级经理，负责技术和管理人才招聘，9年HR经验', 'https://img1.baidu.com/it/u=2907521993,3901518141&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500', 'recruiter', 8, 1, '2025-02-20 10:00:00', '2025-02-20 10:00:00', 0);

-- ----------------------------
-- Table structure for tb_chat_message
-- ----------------------------
DROP TABLE IF EXISTS `tb_chat_message`;
CREATE TABLE `tb_chat_message`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `interview_id` bigint NOT NULL COMMENT '面试ID',
  `sender_id` bigint NOT NULL COMMENT '发送者ID',
  `receiver_id` bigint NOT NULL COMMENT '接收者ID',
  `content` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '消息内容',
  `type` int NOT NULL DEFAULT 0 COMMENT '消息类型 (0-文本, 1-图片, 2-系统消息)',
  `is_read` int NOT NULL DEFAULT 0 COMMENT '是否已读 (0-未读, 1-已读)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `deleted` int NOT NULL DEFAULT 0 COMMENT '是否删除 (0-未删除, 1-已删除)',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_interview_id`(`interview_id` ASC) USING BTREE,
  INDEX `idx_sender_id`(`sender_id` ASC) USING BTREE,
  INDEX `idx_receiver_id`(`receiver_id` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '聊天消息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_chat_message
-- ----------------------------
INSERT INTO `tb_chat_message` VALUES (1, 2, 3, 9, '你好', 0, 0, '2026-08-11 15:25:35', 0);
INSERT INTO `tb_chat_message` VALUES (2, 2, 9, 3, '🤝您好 有什么需求', 0, 0, '2026-08-11 15:26:39', 0);
INSERT INTO `tb_chat_message` VALUES (3, 11, 4, 9, '面试结束后，大概多久会有结果通知？', 0, 0, '2026-08-12 11:37:46', 0);
INSERT INTO `tb_chat_message` VALUES (4, 11, 4, 9, '😎', 0, 0, '2026-08-12 11:37:50', 0);
INSERT INTO `tb_chat_message` VALUES (5, 11, 4, 9, '你好💡', 0, 0, '2026-08-12 11:49:59', 0);

SET FOREIGN_KEY_CHECKS = 1;
