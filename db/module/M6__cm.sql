-- M6 社区交流与内容审核：表结构分片，与 db/V1.0__schema.sql 一致
-- 模块：cm　日期：2026-12-09

DROP TABLE IF EXISTS `cm_post`;
CREATE TABLE `cm_post` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `author_id` BIGINT UNSIGNED NOT NULL COMMENT '作者',
  `category` VARCHAR(20) NOT NULL COMMENT 'SCIENCE 科普分享、OBSERVE 观察分享、IDENTIFY 识别交流、OTHER 其他',
  `title` VARCHAR(200) NOT NULL COMMENT '标题',
  `content` TEXT NOT NULL COMMENT '正文',
  `status` VARCHAR(20) NOT NULL COMMENT 'DRAFT 草稿、PENDING 待审核、PUBLISHED 已发布、RETURNED 退回修改、OFFLINE 已下架',
  `observation_id` BIGINT UNSIGNED NULL COMMENT '关联观察记录，须校验公开范围',
  `cover_file_id` BIGINT UNSIGNED NULL COMMENT '封面图',
  `is_featured` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '首页科普精选标志，默认 0，仅管理员可置',
  `view_count` INT NOT NULL DEFAULT 0 COMMENT '浏览数，默认 0',
  `like_count` INT NOT NULL DEFAULT 0 COMMENT '点赞数，默认 0，与 cm_like 同事务维护',
  `comment_count` INT NOT NULL DEFAULT 0 COMMENT '评论数，默认 0',
  `publish_time` DATETIME NULL COMMENT '发布时间，未发布为空',
  `audit_opinion` VARCHAR(255) NULL COMMENT '最近一次审核意见',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  KEY `idx_status_time` (`status`, `publish_time`),
  KEY `idx_author` (`author_id`),
  KEY `idx_category` (`category`),
  KEY `idx_featured` (`is_featured`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='社区帖子';

DROP TABLE IF EXISTS `cm_comment`;
CREATE TABLE `cm_comment` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `post_id` BIGINT UNSIGNED NOT NULL COMMENT '所属帖子',
  `user_id` BIGINT UNSIGNED NOT NULL COMMENT '评论人',
  `parent_id` BIGINT UNSIGNED NOT NULL COMMENT '父评论，0 为一级评论',
  `content` VARCHAR(1000) NOT NULL COMMENT '评论内容，输出转义',
  `status` VARCHAR(20) NOT NULL COMMENT 'NORMAL 正常、HIDDEN 已隐藏、DELETED 已删除',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  KEY `idx_post_status` (`post_id`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='帖子评论';

DROP TABLE IF EXISTS `cm_like`;
CREATE TABLE `cm_like` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `post_id` BIGINT UNSIGNED NOT NULL COMMENT '帖子，唯一约束 (post_id, user_id)',
  `user_id` BIGINT UNSIGNED NOT NULL COMMENT '点赞人',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_post_user` (`post_id`, `user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='帖子点赞';

DROP TABLE IF EXISTS `cm_report`;
CREATE TABLE `cm_report` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `target_type` VARCHAR(20) NOT NULL COMMENT 'POST 帖子、COMMENT 评论',
  `target_id` BIGINT UNSIGNED NOT NULL COMMENT '被举报对象主键',
  `reporter_id` BIGINT UNSIGNED NOT NULL COMMENT '举报人',
  `reason` VARCHAR(50) NOT NULL COMMENT '举报原因分类：违规内容、攻击谩骂、广告垃圾、其他',
  `content` VARCHAR(500) NULL COMMENT '补充说明',
  `status` VARCHAR(20) NOT NULL COMMENT 'PENDING 待处理、HANDLED 已处理、REJECTED 不予受理',
  `handler_id` BIGINT UNSIGNED NULL COMMENT '处理人',
  `handle_time` DATETIME NULL COMMENT '处理时间',
  `handle_opinion` VARCHAR(255) NULL COMMENT '处理意见',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  KEY `idx_status_time` (`status`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='内容举报';

DROP TABLE IF EXISTS `cm_review`;
CREATE TABLE `cm_review` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `target_type` VARCHAR(20) NOT NULL COMMENT 'POST 帖子、COMMENT 评论、REPORT 举报',
  `target_id` BIGINT UNSIGNED NOT NULL COMMENT '对象主键',
  `reviewer_id` BIGINT UNSIGNED NOT NULL COMMENT '审核人',
  `result` VARCHAR(20) NOT NULL COMMENT 'PASS 通过、RETURN 退回修改、OFFLINE 下架',
  `opinion` VARCHAR(255) NULL COMMENT '审核意见',
  `review_time` DATETIME NOT NULL COMMENT '审核时间，审核留痕不可改',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_target` (`target_type`, `target_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='审核记录';

-- 演示帖子（作者取初始化账号 admin / expert，状态为已发布，便于首页与社区展示）
INSERT IGNORE INTO `cm_post` (`id`, `author_id`, `category`, `title`, `content`, `status`, `observation_id`,
                              `cover_file_id`, `is_featured`, `view_count`, `like_count`, `comment_count`,
                              `publish_time`, `audit_opinion`, `create_by`)
VALUES
(1, 1, 'SCIENCE', '城市绿地里的常见鸟类观察笔记',
 '连续三周在同一片绿地做定点观察，记录了白头鹎、喜鹊、珠颈斑鸠的活动时段。清晨六点到八点是鸣叫高峰，午后活动明显减少。建议观察时保持十米以上距离，不投喂、不播放鸟鸣引诱。',
 'PUBLISHED', NULL, NULL, 1, 0, 0, 0, NOW(), '内容合规，通过', 1),
(2, 3, 'OBSERVE', '春季林下草本识别小结',
 '林下草本最容易混淆的是叶片形状相近的几种蒿类。我的做法是先看叶背是否有绒毛，再看花序排列方式，最后对照分类检索表。本期记录了 12 种，附上每种的关键识别特征与拍摄要点。',
 'PUBLISHED', NULL, NULL, 0, 0, 0, 0, NOW(), '内容合规，通过', 3);
