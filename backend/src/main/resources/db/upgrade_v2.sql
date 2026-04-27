-- ============================================
-- 企业OA系统新增功能表结构
-- 创建时间: 2024-01-01
-- 功能模块: 知识库、文档管理、消息增强
-- ============================================

USE qiyeoa;

-- ============================================
-- 1. 消息表增强 - 添加批量操作所需的索引
-- ============================================

-- 为消息表添加索引以优化查询性能
ALTER TABLE `message` ADD INDEX `idx_status_deleted` (`is_read`, `deleted`);
ALTER TABLE `message` ADD INDEX `idx_create_time` (`create_time`);

-- ============================================
-- 2. 知识库模块
-- ============================================

-- 知识分类表
CREATE TABLE IF NOT EXISTS `knowledge_category` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `category_name` varchar(100) NOT NULL COMMENT '分类名称',
  `category_code` varchar(50) NOT NULL COMMENT '分类编码',
  `parent_id` bigint(20) DEFAULT 0 COMMENT '父分类ID',
  `sort` int(11) DEFAULT 0 COMMENT '排序',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态 1:正常 0:禁用',
  `create_by` bigint(20) DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint(20) DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除 1:是 0:否',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_category_code` (`category_code`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识分类表';

-- 知识文章表
CREATE TABLE IF NOT EXISTS `knowledge` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `category_id` bigint(20) NOT NULL COMMENT '分类ID',
  `title` varchar(200) NOT NULL COMMENT '标题',
  `summary` varchar(500) DEFAULT NULL COMMENT '摘要',
  `content` text COMMENT '内容',
  `tags` varchar(500) DEFAULT NULL COMMENT '标签(逗号分隔)',
  `attachments` text COMMENT '附件URL列表',
  `author_id` bigint(20) NOT NULL COMMENT '作者ID',
  `author_name` varchar(50) NOT NULL COMMENT '作者姓名',
  `view_count` int(11) DEFAULT 0 COMMENT '浏览次数',
  `like_count` int(11) DEFAULT 0 COMMENT '点赞次数',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态 1:发布 0:草稿',
  `is_top` tinyint(1) DEFAULT 0 COMMENT '是否置顶 1:是 0:否',
  `is_featured` tinyint(1) DEFAULT 0 COMMENT '是否精选 1:是 0:否',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除 1:是 0:否',
  PRIMARY KEY (`id`),
  KEY `idx_category_id` (`category_id`),
  KEY `idx_author_id` (`author_id`),
  KEY `idx_status` (`status`),
  KEY `idx_is_top` (`is_top`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识文章表';

-- 知识FAQ表
CREATE TABLE IF NOT EXISTS `knowledge_faq` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `category_id` bigint(20) DEFAULT NULL COMMENT '分类ID',
  `question` varchar(500) NOT NULL COMMENT '问题',
  `answer` text NOT NULL COMMENT '答案',
  `sort` int(11) DEFAULT 0 COMMENT '排序',
  `view_count` int(11) DEFAULT 0 COMMENT '浏览次数',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态 1:启用 0:禁用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除 1:是 0:否',
  PRIMARY KEY (`id`),
  KEY `idx_category_id` (`category_id`),
  KEY `idx_sort` (`sort`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识FAQ表';

-- ============================================
-- 3. 文档管理模块
-- ============================================

-- 文档文件夹表
CREATE TABLE IF NOT EXISTS `document_folder` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `folder_name` varchar(100) NOT NULL COMMENT '文件夹名称',
  `parent_id` bigint(20) DEFAULT 0 COMMENT '父文件夹ID',
  `owner_id` bigint(20) NOT NULL COMMENT '所有者ID',
  `owner_name` varchar(50) NOT NULL COMMENT '所有者姓名',
  `description` varchar(500) DEFAULT NULL COMMENT '描述',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态 1:正常 0:禁用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除 1:是 0:否',
  PRIMARY KEY (`id`),
  KEY `idx_owner_id` (`owner_id`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文档文件夹表';

-- 文档表
CREATE TABLE IF NOT EXISTS `document` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `file_name` varchar(200) NOT NULL COMMENT '存储文件名',
  `original_name` varchar(200) NOT NULL COMMENT '原始文件名',
  `file_type` varchar(50) NOT NULL COMMENT '文件类型',
  `file_size` bigint(20) DEFAULT 0 COMMENT '文件大小(字节)',
  `file_path` varchar(500) NOT NULL COMMENT '文件存储路径',
  `file_extension` varchar(20) DEFAULT NULL COMMENT '文件扩展名',
  `folder_id` bigint(20) DEFAULT 0 COMMENT '文件夹ID',
  `owner_id` bigint(20) NOT NULL COMMENT '所有者ID',
  `owner_name` varchar(50) NOT NULL COMMENT '所有者姓名',
  `tags` varchar(500) DEFAULT NULL COMMENT '标签(逗号分隔)',
  `description` varchar(500) DEFAULT NULL COMMENT '描述',
  `download_count` int(11) DEFAULT 0 COMMENT '下载次数',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态 1:正常 0:禁用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除 1:是 0:否',
  PRIMARY KEY (`id`),
  KEY `idx_owner_id` (`owner_id`),
  KEY `idx_folder_id` (`folder_id`),
  KEY `idx_file_type` (`file_type`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文档表';

-- 文档分享表
CREATE TABLE IF NOT EXISTS `document_share` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `document_id` bigint(20) NOT NULL COMMENT '文档ID',
  `document_name` varchar(200) NOT NULL COMMENT '文档名称',
  `share_user_id` bigint(20) NOT NULL COMMENT '分享人ID',
  `share_user_name` varchar(50) NOT NULL COMMENT '分享人姓名',
  `share_type` tinyint(1) DEFAULT 1 COMMENT '分享类型 1:公开链接 2:指定人员',
  `share_target_ids` text COMMENT '分享目标ID列表(指定人员时)',
  `share_target_names` text COMMENT '分享目标姓名列表(指定人员时)',
  `expire_time` datetime DEFAULT NULL COMMENT '过期时间(为空则永不过期)',
  `download_limit` int(11) DEFAULT 0 COMMENT '下载次数限制(0为不限制)',
  `download_count` int(11) DEFAULT 0 COMMENT '已下载次数',
  `share_code` varchar(50) NOT NULL COMMENT '分享码',
  `share_url` varchar(500) DEFAULT NULL COMMENT '分享链接',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态 1:有效 0:已取消',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除 1:是 0:否',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_share_code` (`share_code`),
  KEY `idx_document_id` (`document_id`),
  KEY `idx_share_user_id` (`share_user_id`),
  KEY `idx_status` (`status`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文档分享表';

-- ============================================
-- 4. 菜单数据 - 新增知识库和文档管理菜单
-- ============================================

-- 查询最大菜单ID，用于生成新的菜单ID
SET @max_menu_id = (SELECT IFNULL(MAX(id), 0) FROM sys_menu);

-- 知识库菜单
SET @knowledge_menu_id = @max_menu_id + 1;
INSERT INTO `sys_menu` (`id`, `menu_name`, `parent_id`, `path`, `component`, `icon`, `menu_type`, `permission`, `sort`, `status`) VALUES
(@knowledge_menu_id, '知识库', 0, '/knowledge', '', 'Reading', 1, '', 8, 1);

-- 知识文章子菜单
INSERT INTO `sys_menu` (`id`, `menu_name`, `parent_id`, `path`, `component`, `icon`, `menu_type`, `permission`, `sort`, `status`) VALUES
(@knowledge_menu_id + 1, '知识文章', @knowledge_menu_id, '/knowledge/index', 'knowledge/index', 'Document', 1, 'knowledge:article:list', 1, 1),
(@knowledge_menu_id + 2, '常见问题', @knowledge_menu_id, '/knowledge/faq', 'knowledge/faq', 'QuestionFilled', 1, 'knowledge:faq:list', 2, 1);

-- 文档管理菜单
SET @document_menu_id = @max_menu_id + 4;
INSERT INTO `sys_menu` (`id`, `menu_name`, `parent_id`, `path`, `component`, `icon`, `menu_type`, `permission`, `sort`, `status`) VALUES
(@document_menu_id, '文档管理', 0, '/document', '', 'FolderOpened', 1, '', 9, 1);

-- 文档管理子菜单
INSERT INTO `sys_menu` (`id`, `menu_name`, `parent_id`, `path`, `component`, `icon`, `menu_type`, `permission`, `sort`, `status`) VALUES
(@document_menu_id + 1, '文档列表', @document_menu_id, '/document/index', 'document/index', 'List', 1, 'document:list', 1, 1),
(@document_menu_id + 2, '共享文档', @document_menu_id, '/document/share', 'document/share', 'Share', 1, 'document:share:list', 2, 1);

-- ============================================
-- 5. 角色菜单关联 - 为管理员角色分配新菜单
-- ============================================

-- 为管理员角色(role_id=1)分配新菜单
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(1, @knowledge_menu_id),
(1, @knowledge_menu_id + 1),
(1, @knowledge_menu_id + 2),
(1, @document_menu_id),
(1, @document_menu_id + 1),
(1, @document_menu_id + 2);

-- 为经理角色(role_id=2)分配新菜单
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(2, @knowledge_menu_id),
(2, @knowledge_menu_id + 1),
(2, @knowledge_menu_id + 2),
(2, @document_menu_id),
(2, @document_menu_id + 1),
(2, @document_menu_id + 2);

-- 为普通员工角色(role_id=3)分配部分新菜单
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(3, @knowledge_menu_id),
(3, @knowledge_menu_id + 1),
(3, @knowledge_menu_id + 2),
(3, @document_menu_id),
(3, @document_menu_id + 1);

-- ============================================
-- 6. 初始化数据
-- ============================================

-- 初始化知识分类
INSERT INTO `knowledge_category` (`id`, `category_name`, `category_code`, `parent_id`, `sort`, `status`) VALUES
(1, '技术文档', 'TECH', 0, 1, 1),
(2, '管理制度', 'POLICY', 0, 2, 1),
(3, '培训资料', 'TRAIN', 0, 3, 1),
(4, '常见问题', 'FAQ', 0, 4, 1);

-- 初始化示例知识文章
INSERT INTO `knowledge` (`id`, `category_id`, `title`, `summary`, `content`, `tags`, `author_id`, `author_name`, `view_count`, `like_count`, `status`, `is_top`) VALUES
(1, 1, '如何配置开发环境', '本文档详细介绍了如何在本地环境配置开发环境，包括JDK、Maven、Node.js等必要工具的安装和配置。', '## 环境配置指南\n\n### 1. JDK安装\n\n请下载JDK 17或更高版本...\n\n### 2. Maven配置\n\n配置Maven镜像源...', '开发,环境,配置', 1, '系统管理员', 128, 15, 1, 1),
(2, 2, '员工考勤管理制度', '为了规范公司考勤管理，特制定本制度。本制度适用于公司全体员工。', '## 第一章 总则\n\n第一条 为规范公司考勤管理...', '制度,考勤,管理', 1, '系统管理员', 256, 8, 1, 0),
(3, 3, 'Git使用培训教程', '本教程介绍了Git的基本使用方法，包括仓库初始化、提交、分支管理等常用操作。', '## Git入门教程\n\n### 初始化仓库\n\n```bash\ngit init\n```', 'Git,版本控制,培训', 1, '系统管理员', 89, 22, 1, 0);

-- 初始化示例FAQ
INSERT INTO `knowledge_faq` (`id`, `category_id`, `question`, `answer`, `sort`, `view_count`, `status`) VALUES
(1, 4, '如何连接公司WiFi？', '公司WiFi名称为：Company-WiFi\n\n连接步骤：\n1. 在无线网络列表中选择 "Company-WiFi"\n2. 输入密码：Company@2024\n3. 点击连接即可\n\n如果连接遇到问题，请联系IT部门。', 1, 156, 1),
(2, 4, 'VPN如何配置？', 'VPN配置步骤：\n\n1. 下载并安装AnyConnect客户端\n2. 打开客户端，输入服务器地址：vpn.company.com\n3. 输入域账号和密码\n4. 点击连接', 2, 98, 1),
(3, 4, '年假如何计算？', '年假计算规则：\n\n1. 工作满1年不满10年：5天\n2. 工作满10年不满20年：10天\n3. 工作满20年以上：15天\n\n注意事项：\n- 年假当年有效，可结转至下一年3月31日\n- 年假申请需提前3天提交审批', 3, 312, 1);
