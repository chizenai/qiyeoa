-- 创建数据库
CREATE DATABASE IF NOT EXISTS qiyeoa DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE qiyeoa;

-- ============================================
-- 系统管理表
-- ============================================

-- 验证码表
CREATE TABLE `sys_captcha` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `uuid` varchar(64) NOT NULL COMMENT '验证码唯一标识',
  `code` varchar(10) NOT NULL COMMENT '验证码',
  `expire_time` datetime NOT NULL COMMENT '过期时间',
  `is_used` tinyint(1) DEFAULT 0 COMMENT '是否已使用 0:否 1:是',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除 1:是 0:否',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_uuid` (`uuid`),
  KEY `idx_expire_time` (`expire_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='验证码表';

-- 登录失败记录表
CREATE TABLE `sys_login_fail` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `fail_count` int(11) DEFAULT 0 COMMENT '失败次数',
  `last_fail_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '最后失败时间',
  `need_captcha` tinyint(1) DEFAULT 0 COMMENT '是否需要验证码 0:否 1:是',
  `expire_time` datetime DEFAULT NULL COMMENT '过期时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除 1:是 0:否',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_expire_time` (`expire_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录失败记录表';

-- 用户表
CREATE TABLE `sys_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(200) NOT NULL COMMENT '密码',
  `name` varchar(50) NOT NULL COMMENT '姓名',
  `avatar` varchar(500) DEFAULT NULL COMMENT '头像',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `dept_id` bigint(20) DEFAULT NULL COMMENT '部门ID',
  `position_id` bigint(20) DEFAULT NULL COMMENT '岗位ID',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态 1:正常 0:禁用',
  `sex` tinyint(1) DEFAULT 1 COMMENT '性别 1:男 0:女',
  `birthday` date DEFAULT NULL COMMENT '生日',
  `create_by` bigint(20) DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint(20) DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除 1:是 0:否',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_dept_id` (`dept_id`),
  KEY `idx_position_id` (`position_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 角色表
CREATE TABLE `sys_role` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `role_name` varchar(50) NOT NULL COMMENT '角色名称',
  `role_code` varchar(50) NOT NULL COMMENT '角色编码',
  `description` varchar(200) DEFAULT NULL COMMENT '描述',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态 1:正常 0:禁用',
  `create_by` bigint(20) DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint(20) DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除 1:是 0:否',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 菜单表
CREATE TABLE `sys_menu` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `menu_name` varchar(50) NOT NULL COMMENT '菜单名称',
  `parent_id` bigint(20) DEFAULT 0 COMMENT '父菜单ID',
  `path` varchar(200) DEFAULT NULL COMMENT '路由路径',
  `component` varchar(200) DEFAULT NULL COMMENT '组件路径',
  `icon` varchar(100) DEFAULT NULL COMMENT '图标',
  `menu_type` tinyint(1) DEFAULT 1 COMMENT '菜单类型 1:菜单 2:按钮',
  `permission` varchar(100) DEFAULT NULL COMMENT '权限标识',
  `sort` int(11) DEFAULT 0 COMMENT '排序',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态 1:正常 0:禁用',
  `create_by` bigint(20) DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint(20) DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除 1:是 0:否',
  PRIMARY KEY (`id`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

-- 部门表
CREATE TABLE `sys_dept` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `dept_name` varchar(50) NOT NULL COMMENT '部门名称',
  `parent_id` bigint(20) DEFAULT 0 COMMENT '父部门ID',
  `ancestors` varchar(500) DEFAULT NULL COMMENT '祖级列表',
  `leader_id` bigint(20) DEFAULT NULL COMMENT '负责人ID',
  `phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `sort` int(11) DEFAULT 0 COMMENT '排序',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态 1:正常 0:禁用',
  `create_by` bigint(20) DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint(20) DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除 1:是 0:否',
  PRIMARY KEY (`id`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表';

-- 岗位表
CREATE TABLE `sys_position` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `position_name` varchar(50) NOT NULL COMMENT '岗位名称',
  `position_code` varchar(50) NOT NULL COMMENT '岗位编码',
  `sort` int(11) DEFAULT 0 COMMENT '排序',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态 1:正常 0:禁用',
  `create_by` bigint(20) DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint(20) DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除 1:是 0:否',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_position_code` (`position_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='岗位表';

-- 用户角色关联表
CREATE TABLE `sys_user_role` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `role_id` bigint(20) NOT NULL COMMENT '角色ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_role` (`user_id`, `role_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- 角色菜单关联表
CREATE TABLE `sys_role_menu` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `role_id` bigint(20) NOT NULL COMMENT '角色ID',
  `menu_id` bigint(20) NOT NULL COMMENT '菜单ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_menu` (`role_id`, `menu_id`),
  KEY `idx_role_id` (`role_id`),
  KEY `idx_menu_id` (`menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- 人员档案表
CREATE TABLE `sys_archive` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `id_card` varchar(18) DEFAULT NULL COMMENT '身份证号',
  `address` varchar(200) DEFAULT NULL COMMENT '籍贯地址',
  `education` varchar(50) DEFAULT NULL COMMENT '学历',
  `school` varchar(100) DEFAULT NULL COMMENT '毕业院校',
  `major` varchar(100) DEFAULT NULL COMMENT '专业',
  `entry_date` date DEFAULT NULL COMMENT '入职日期',
  `contract_start` date DEFAULT NULL COMMENT '合同开始日期',
  `contract_end` date DEFAULT NULL COMMENT '合同结束日期',
  `emergency_contact` varchar(50) DEFAULT NULL COMMENT '紧急联系人',
  `emergency_phone` varchar(20) DEFAULT NULL COMMENT '紧急联系电话',
  `remark` text COMMENT '备注',
  `create_by` bigint(20) DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint(20) DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除 1:是 0:否',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='人员档案表';

-- ============================================
-- 考勤管理表
-- ============================================

-- 打卡记录表
CREATE TABLE `attendance_punch` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `punch_date` date NOT NULL COMMENT '打卡日期',
  `punch_time` datetime NOT NULL COMMENT '打卡时间',
  `punch_type` tinyint(1) NOT NULL COMMENT '打卡类型 1:上班打卡 2:下班打卡',
  `location_type` tinyint(1) DEFAULT 1 COMMENT '打卡方式 1:网页打卡 2:定位打卡',
  `longitude` decimal(10,7) DEFAULT NULL COMMENT '经度',
  `latitude` decimal(10,7) DEFAULT NULL COMMENT '纬度',
  `address` varchar(200) DEFAULT NULL COMMENT '打卡地址',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态 1:正常 2:迟到 3:早退',
  `create_by` bigint(20) DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint(20) DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除 1:是 0:否',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_punch_date` (`punch_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='打卡记录表';

-- 考勤排班表
CREATE TABLE `attendance_schedule` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `schedule_name` varchar(50) NOT NULL COMMENT '排班名称',
  `start_time` time NOT NULL COMMENT '上班时间',
  `end_time` time NOT NULL COMMENT '下班时间',
  `late_minutes` int(11) DEFAULT 30 COMMENT '迟到判定迟到分钟数',
  `early_minutes` int(11) DEFAULT 30 COMMENT '早退判定分钟数',
  `work_days` varchar(50) DEFAULT '1,2,3,4,5' COMMENT '工作日 1-7 对应周一到周日',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态 1:启用 0:禁用',
  `create_by` bigint(20) DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint(20) DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除 1:是 0:否',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考勤排班表';

-- 用户排班关联表
CREATE TABLE `attendance_user_schedule` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `schedule_id` bigint(20) NOT NULL COMMENT '排班ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_id` (`user_id`),
  KEY `idx_schedule_id` (`schedule_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户排班关联表';

-- 考勤统计表
CREATE TABLE `attendance_statistics` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `stat_year` int(11) NOT NULL COMMENT '统计年份',
  `stat_month` int(11) NOT NULL COMMENT '统计月份',
  `work_days` int(11) DEFAULT 0 COMMENT '应出勤天数',
  `actual_days` int(11) DEFAULT 0 COMMENT '实际出勤天数',
  `late_days` int(11) DEFAULT 0 COMMENT '迟到天数',
  `early_days` int(11) DEFAULT 0 COMMENT '早退天数',
  `absent_days` int(11) DEFAULT 0 COMMENT '旷工天数',
  `leave_days` int(11) DEFAULT 0 COMMENT '请假天数',
  `overtime_hours` decimal(10,2) DEFAULT 0 COMMENT '加班小时数',
  `create_by` bigint(20) DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint(20) DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除 1:是 0:否',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_month` (`user_id`, `stat_year`, `stat_month`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_year_month` (`stat_year`, `stat_month`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考勤统计表';

-- 考勤异常记录表
CREATE TABLE `attendance_exception` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `exception_date` date NOT NULL COMMENT '异常日期',
  `exception_type` tinyint(1) NOT NULL COMMENT '异常类型 1:迟到 2:早退 3:旷工',
  `punch_record_id` bigint(20) DEFAULT NULL COMMENT '打卡记录ID',
  `minutes` int(11) DEFAULT 0 COMMENT '迟到/早退分钟数',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_by` bigint(20) DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint(20) DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除 1:是 0:否',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_exception_date` (`exception_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考勤异常记录表';

-- ============================================
-- 审批流程表
-- ============================================

-- 审批流程定义表
CREATE TABLE `approval_process` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `process_name` varchar(50) NOT NULL COMMENT '流程名称',
  `process_code` varchar(50) NOT NULL COMMENT '流程编码',
  `process_type` tinyint(1) NOT NULL COMMENT '流程类型 1:请假 2:加班 3:报销 4:出差 5:物资申领',
  `description` varchar(500) DEFAULT NULL COMMENT '流程描述',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态 1:启用 0:禁用',
  `create_by` bigint(20) DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint(20) DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除 1:是 0:否',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_process_code` (`process_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批流程定义表';

-- 审批节点表
CREATE TABLE `approval_node` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `process_id` bigint(20) NOT NULL COMMENT '流程ID',
  `node_name` varchar(50) NOT NULL COMMENT '节点名称',
  `node_order` int(11) NOT NULL COMMENT '节点顺序',
  `approve_type` tinyint(1) NOT NULL COMMENT '审批人类型 1:指定人员 2:部门负责人 3:上级领导',
  `approver_ids` text COMMENT '审批人ID列表',
  `approve_rule` tinyint(1) DEFAULT 1 COMMENT '审批规则 1:或签 2:会签',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态 1:启用 0:禁用',
  `create_by` bigint(20) DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint(20) DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除 1:是 0:否',
  PRIMARY KEY (`id`),
  KEY `idx_process_id` (`process_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批节点表';

-- 审批申请主表
CREATE TABLE `approval_application` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `application_no` varchar(50) NOT NULL COMMENT '申请单号',
  `process_id` bigint(20) NOT NULL COMMENT '流程ID',
  `process_type` tinyint(1) NOT NULL COMMENT '流程类型',
  `title` varchar(200) NOT NULL COMMENT '申请标题',
  `user_id` bigint(20) NOT NULL COMMENT '申请人ID',
  `dept_id` bigint(20) DEFAULT NULL COMMENT '申请部门ID',
  `status` tinyint(1) DEFAULT 0 COMMENT '状态 0:草稿 1:审批中 2:已通过 3:已驳回 4:已撤销',
  `current_node_id` bigint(20) DEFAULT NULL COMMENT '当前节点ID',
  `start_time` datetime DEFAULT NULL COMMENT '开始时间',
  `end_time` datetime DEFAULT NULL COMMENT '结束时间',
  `remark` text COMMENT '备注',
  `create_by` bigint(20) DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint(20) DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除 1:是 0:否',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_application_no` (`application_no`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_process_id` (`process_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批申请主表';

-- 请假申请表
CREATE TABLE `approval_leave` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `application_id` bigint(20) NOT NULL COMMENT '申请ID',
  `leave_type` tinyint(1) NOT NULL COMMENT '请假类型 1:年假 2:病假 3:事假 4:婚假 5:产假 6:其他',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `leave_days` decimal(10,2) NOT NULL COMMENT '请假天数',
  `reason` varchar(500) NOT NULL COMMENT '请假原因',
  `attachments` text COMMENT '附件URL列表',
  `create_by` bigint(20) DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint(20) DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除 1:是 0:否',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_application_id` (`application_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='请假申请表';

-- 加班申请表
CREATE TABLE `approval_overtime` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `application_id` bigint(20) NOT NULL COMMENT '申请ID',
  `overtime_type` tinyint(1) NOT NULL COMMENT '加班类型 1:工作日加班 2:周末加班 3:节假日加班',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `overtime_hours` decimal(10,2) NOT NULL COMMENT '加班小时数',
  `reason` varchar(500) NOT NULL COMMENT '加班原因',
  `attachments` text COMMENT '附件URL列表',
  `create_by` bigint(20) DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint(20) DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除 1:是 0:否',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_application_id` (`application_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='加班申请表';

-- 报销申请表
CREATE TABLE `approval_expense` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `application_id` bigint(20) NOT NULL COMMENT '申请ID',
  `expense_type` tinyint(1) NOT NULL COMMENT '报销类型 1:差旅费 2:招待费 3:办公用品 4:交通费 5:其他',
  `amount` decimal(12,2) NOT NULL COMMENT '报销金额',
  `expense_date` date NOT NULL COMMENT '发生日期',
  `reason` varchar(500) NOT NULL COMMENT '报销事由',
  `attachments` text COMMENT '附件URL列表',
  `create_by` bigint(20) DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint(20) DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除 1:是 0:否',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_application_id` (`application_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报销申请表';

-- 出差申请表
CREATE TABLE `approval_travel` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `application_id` bigint(20) NOT NULL COMMENT '申请ID',
  `destination` varchar(200) NOT NULL COMMENT '出差地点',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `travel_days` decimal(10,2) NOT NULL COMMENT '出差天数',
  `purpose` varchar(500) NOT NULL COMMENT '出差目的',
  `transportation` varchar(200) DEFAULT NULL COMMENT '交通工具',
  `advance_amount` decimal(12,2) DEFAULT 0 COMMENT '预支金额',
  `attachments` text COMMENT '附件URL列表',
  `create_by` bigint(20) DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint(20) DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除 1:是 0:否',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_application_id` (`application_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='出差申请表';

-- 物资申领表
CREATE TABLE `approval_supply` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `application_id` bigint(20) NOT NULL COMMENT '申请ID',
  `supply_name` varchar(200) NOT NULL COMMENT '物资名称',
  `supply_type` varchar(50) DEFAULT NULL COMMENT '物资类型',
  `quantity` int(11) NOT NULL COMMENT '数量',
  `unit` varchar(20) DEFAULT NULL COMMENT '单位',
  `reason` varchar(500) NOT NULL COMMENT '申领原因',
  `attachments` text COMMENT '附件URL列表',
  `create_by` bigint(20) DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint(20) DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除 1:是 0:否',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_application_id` (`application_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物资申领表';

-- 审批记录表
CREATE TABLE `approval_record` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `application_id` bigint(20) NOT NULL COMMENT '申请ID',
  `node_id` bigint(20) NOT NULL COMMENT '节点ID',
  `node_name` varchar(50) NOT NULL COMMENT '节点名称',
  `approver_id` bigint(20) NOT NULL COMMENT '审批人ID',
  `approver_name` varchar(50) NOT NULL COMMENT '审批人姓名',
  `approve_time` datetime DEFAULT NULL COMMENT '审批时间',
  `approve_result` tinyint(1) DEFAULT NULL COMMENT '审批结果 1:通过 2:驳回',
  `comment` varchar(500) DEFAULT NULL COMMENT '审批意见',
  `create_by` bigint(20) DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint(20) DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除 1:是 0:否',
  PRIMARY KEY (`id`),
  KEY `idx_application_id` (`application_id`),
  KEY `idx_approver_id` (`approver_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批记录表';

-- 审批抄送人表
CREATE TABLE `approval_cc` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `application_id` bigint(20) NOT NULL COMMENT '申请ID',
  `user_id` bigint(20) NOT NULL COMMENT '抄送人ID',
  `is_read` tinyint(1) DEFAULT 0 COMMENT '是否已读 1:是 0:否',
  `read_time` datetime DEFAULT NULL COMMENT '阅读时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_application_id` (`application_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批抄送人表';

-- ============================================
-- 公告通知表
-- ============================================

-- 公告表
CREATE TABLE `notice` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `title` varchar(200) NOT NULL COMMENT '标题',
  `content` text NOT NULL COMMENT '内容',
  `notice_type` tinyint(1) NOT NULL COMMENT '公告类型 1:部门通知 2:首页公告',
  `dept_id` bigint(20) DEFAULT NULL COMMENT '部门ID(部门通知时必填)',
  `is_popup` tinyint(1) DEFAULT 0 COMMENT '是否弹窗提醒 1:是 0:否',
  `level` tinyint(1) DEFAULT 0 COMMENT '优先级 0:普通 1:重要',
  `publisher_id` bigint(20) NOT NULL COMMENT '发布人ID',
  `publisher_name` varchar(50) NOT NULL COMMENT '发布人姓名',
  `publish_time` datetime DEFAULT NULL COMMENT '发布时间',
  `status` tinyint(1) DEFAULT 0 COMMENT '状态 0:草稿 1:已发布 2:已撤回',
  `view_count` int(11) DEFAULT 0 COMMENT '浏览次数',
  `create_by` bigint(20) DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint(20) DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除 1:是 0:否',
  PRIMARY KEY (`id`),
  KEY `idx_notice_type` (`notice_type`),
  KEY `idx_dept_id` (`dept_id`),
  KEY `idx_publisher_id` (`publisher_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- 公告阅读记录表
CREATE TABLE `notice_read` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `notice_id` bigint(20) NOT NULL COMMENT '公告ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `read_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '阅读时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_notice_user` (`notice_id`, `user_id`),
  KEY `idx_notice_id` (`notice_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告阅读记录表';

-- 消息表
CREATE TABLE `message` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint(20) NOT NULL COMMENT '接收人ID',
  `sender_id` bigint(20) DEFAULT NULL COMMENT '发送人ID',
  `sender_name` varchar(50) DEFAULT NULL COMMENT '发送人姓名',
  `message_type` tinyint(1) NOT NULL COMMENT '消息类型 1:系统消息 2:审批消息 3:公告消息 4:会议提醒',
  `title` varchar(200) NOT NULL COMMENT '标题',
  `content` varchar(500) DEFAULT NULL COMMENT '内容',
  `business_type` tinyint(1) DEFAULT NULL COMMENT '业务类型',
  `business_id` bigint(20) DEFAULT NULL COMMENT '业务ID',
  `is_read` tinyint(1) DEFAULT 0 COMMENT '是否已读 1:是 0:否',
  `read_time` datetime DEFAULT NULL COMMENT '阅读时间',
  `create_by` bigint(20) DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint(20) DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除 1:是 0:否',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_sender_id` (`sender_id`),
  KEY `idx_is_read` (`is_read`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息表';

-- ============================================
-- 工作报告表
-- ============================================

-- 工作报告表
CREATE TABLE `work_report` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `report_type` tinyint(1) NOT NULL COMMENT '报告类型 1:日报 2:周报 3:月报',
  `report_date` date NOT NULL COMMENT '报告日期(日报:当天 周报:周日 月报:月末)',
  `start_date` date DEFAULT NULL COMMENT '开始日期(周报/月报)',
  `end_date` date DEFAULT NULL COMMENT '结束日期(周报/月报)',
  `user_id` bigint(20) NOT NULL COMMENT '报告人ID',
  `dept_id` bigint(20) DEFAULT NULL COMMENT '部门ID',
  `title` varchar(200) DEFAULT NULL COMMENT '标题',
  `content` text NOT NULL COMMENT '工作内容',
  `plan` text COMMENT '明日/下周/下月计划',
  `problem` text COMMENT '问题与建议',
  `reviewer_id` bigint(20) DEFAULT NULL COMMENT '评阅人ID',
  `reviewer_name` varchar(50) DEFAULT NULL COMMENT '评阅人姓名',
  `review_comment` text COMMENT '评阅意见',
  `review_time` datetime DEFAULT NULL COMMENT '评阅时间',
  `is_archived` tinyint(1) DEFAULT 0 COMMENT '是否归档 1:是 0:否',
  `archive_time` datetime DEFAULT NULL COMMENT '归档时间',
  `create_by` bigint(20) DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint(20) DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除 1:是 0:否',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_dept_id` (`dept_id`),
  KEY `idx_report_type` (`report_type`),
  KEY `idx_report_date` (`report_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工作报告表';

-- ============================================
-- 会议室预约表
-- ============================================

-- 会议室表
CREATE TABLE `meeting_room` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `room_name` varchar(50) NOT NULL COMMENT '会议室名称',
  `room_code` varchar(50) NOT NULL COMMENT '会议室编码',
  `location` varchar(200) DEFAULT NULL COMMENT '位置',
  `capacity` int(11) DEFAULT 0 COMMENT '容纳人数',
  `equipment` varchar(500) DEFAULT NULL COMMENT '设备配置',
  `description` varchar(500) DEFAULT NULL COMMENT '描述',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态 1:可用 0:不可用',
  `create_by` bigint(20) DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint(20) DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除 1:是 0:否',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_room_code` (`room_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会议室表';

-- 会议室预约表
CREATE TABLE `meeting_reservation` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `reservation_no` varchar(50) NOT NULL COMMENT '预约单号',
  `room_id` bigint(20) NOT NULL COMMENT '会议室ID',
  `user_id` bigint(20) NOT NULL COMMENT '预约人ID',
  `dept_id` bigint(20) DEFAULT NULL COMMENT '部门ID',
  `title` varchar(200) NOT NULL COMMENT '会议主题',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `attendees` text COMMENT '参会人员ID列表',
  `attendee_names` text COMMENT '参会人员姓名列表',
  `description` varchar(500) DEFAULT NULL COMMENT '会议描述',
  `equipment` varchar(500) DEFAULT NULL COMMENT '使用设备',
  `status` tinyint(1) DEFAULT 0 COMMENT '状态 0:待审核 1:已通过 2:已驳回 3:已取消 4:已完成',
  `reviewer_id` bigint(20) DEFAULT NULL COMMENT '审核人ID',
  `review_comment` varchar(500) DEFAULT NULL COMMENT '审核意见',
  `review_time` datetime DEFAULT NULL COMMENT '审核时间',
  `is_reminded` tinyint(1) DEFAULT 0 COMMENT '是否已提醒 1:是 0:否',
  `remind_time` datetime DEFAULT NULL COMMENT '提醒时间',
  `create_by` bigint(20) DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint(20) DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除 1:是 0:否',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_reservation_no` (`reservation_no`),
  KEY `idx_room_id` (`room_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`),
  KEY `idx_start_time` (`start_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会议室预约表';

-- 会议室使用统计表
CREATE TABLE `meeting_statistics` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `room_id` bigint(20) NOT NULL COMMENT '会议室ID',
  `stat_year` int(11) NOT NULL COMMENT '统计年份',
  `stat_month` int(11) NOT NULL COMMENT '统计月份',
  `reservation_count` int(11) DEFAULT 0 COMMENT '预约次数',
  `use_count` int(11) DEFAULT 0 COMMENT '使用次数',
  `use_hours` decimal(10,2) DEFAULT 0 COMMENT '使用时长(小时)',
  `cancel_count` int(11) DEFAULT 0 COMMENT '取消次数',
  `create_by` bigint(20) DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint(20) DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除 1:是 0:否',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_room_month` (`room_id`, `stat_year`, `stat_month`),
  KEY `idx_room_id` (`room_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会议室使用统计表';

-- ============================================
-- 初始化数据
-- ============================================

-- 初始化部门数据
INSERT INTO `sys_dept` (`id`, `dept_name`, `parent_id`, `ancestors`, `leader_id`, `phone`, `sort`, `status`) VALUES
(1, '总公司', 0, '0', NULL, '010-88888888', 1, 1),
(2, '技术部', 1, '0,1', NULL, '010-88888801', 1, 1),
(3, '市场部', 1, '0,1', NULL, '010-88888802', 2, 1),
(4, '人事部', 1, '0,1', NULL, '010-88888803', 3, 1),
(5, '财务部', 1, '0,1', NULL, '010-88888804', 4, 1),
(6, '行政部', 1, '0,1', NULL, '010-88888805', 5, 1);

-- 初始化岗位数据
INSERT INTO `sys_position` (`id`, `position_name`, `position_code`, `sort`, `status`) VALUES
(1, '总经理', 'GENERAL_MANAGER', 1, 1),
(2, '部门经理', 'DEPT_MANAGER', 2, 1),
(3, '技术总监', 'TECH_DIRECTOR', 3, 1),
(4, '高级开发工程师', 'SENIOR_DEV', 4, 1),
(5, '开发工程师', 'DEV', 5, 1),
(6, '实习生', 'INTERN', 6, 1);

-- 初始化角色数据
INSERT INTO `sys_role` (`id`, `role_name`, `role_code`, `description`, `status`) VALUES
(1, '超级管理员', 'admin', '系统超级管理员，拥有所有权限', 1),
(2, '部门经理', 'manager', '部门经理，拥有部门管理权限', 1),
(3, '普通员工', 'employee', '普通员工，拥有基础权限', 1);

-- 初始化菜单数据
INSERT INTO `sys_menu` (`id`, `menu_name`, `parent_id`, `path`, `component`, `icon`, `menu_type`, `permission`, `sort`, `status`) VALUES
(1, '首页', 0, '/dashboard', 'dashboard/index', 'HomeFilled', 1, '', 1, 1),

(2, '考勤管理', 0, '/attendance', '', 'Clock', 1, '', 2, 1),
(3, '打卡', 2, '/attendance/punch', 'attendance/punch', 'Promotion', 1, 'attendance:punch:list', 1, 1),
(4, '考勤排班', 2, '/attendance/schedule', 'attendance/schedule', 'Calendar', 1, 'attendance:schedule:list', 2, 1),
(5, '考勤统计', 2, '/attendance/statistics', 'attendance/statistics', 'DataLine', 1, 'attendance:statistics:list', 3, 1),
(6, '报表导出', 2, '/attendance/report', 'attendance/report', 'Download', 1, 'attendance:report:list', 4, 1),

(7, '审批管理', 0, '/approval', '', 'Document', 1, '', 3, 1),
(8, '我的审批', 7, '/approval/my-approval', 'approval/my-approval', 'List', 1, 'approval:my:list', 1, 1),
(9, '待办审批', 7, '/approval/pending', 'approval/pending', 'Warning', 1, 'approval:pending:list', 2, 1),
(10, '历史记录', 7, '/approval/history', 'approval/history', 'Timer', 1, 'approval:history:list', 3, 1),
(11, '流程管理', 7, '/approval/process', 'approval/process', 'Operation', 1, 'approval:process:list', 4, 1),

(12, '公告通知', 0, '/notice', '', 'Bell', 1, '', 4, 1),
(13, '部门通知', 12, '/notice/dept-notice', 'notice/dept-notice', 'OfficeBuilding', 1, 'notice:dept:list', 1, 1),
(14, '首页公告', 12, '/notice/home-notice', 'notice/home-notice', 'Megaphone', 1, 'notice:home:list', 2, 1),
(15, '消息提醒', 12, '/notice/message', 'notice/message', 'ChatDotRound', 1, 'notice:message:list', 3, 1),

(16, '工作报告', 0, '/report', '', 'EditPen', 1, '', 5, 1),
(17, '日报', 16, '/report/daily', 'report/daily', 'Document', 1, 'report:daily:list', 1, 1),
(18, '周报', 16, '/report/weekly', 'report/weekly', 'Notebook', 1, 'report:weekly:list', 2, 1),
(19, '月报', 16, '/report/monthly', 'report/monthly', 'Reading', 1, 'report:monthly:list', 3, 1),

(20, '会议室管理', 0, '/meeting', '', 'OfficeBuilding', 1, '', 6, 1),
(21, '会议室预约', 20, '/meeting/reservation', 'meeting/reservation', 'Calendar', 1, 'meeting:reservation:list', 1, 1),
(22, '我的预约', 20, '/meeting/my-reservation', 'meeting/my-reservation', 'List', 1, 'meeting:my:list', 2, 1),
(23, '使用统计', 20, '/meeting/statistics', 'meeting/statistics', 'DataLine', 1, 'meeting:statistics:list', 3, 1),

(24, '系统管理', 0, '/system', '', 'Setting', 1, '', 7, 1),
(25, '员工管理', 24, '/system/user', 'system/user', 'User', 1, 'system:user:list', 1, 1),
(26, '部门架构', 24, '/system/dept', 'system/dept', 'OfficeBuilding', 1, 'system:dept:list', 2, 1),
(27, '角色管理', 24, '/system/role', 'system/role', 'UserFilled', 1, 'system:role:list', 3, 1),
(28, '岗位设置', 24, '/system/position', 'system/position', 'Briefcase', 1, 'system:position:list', 4, 1),
(29, '人员档案', 24, '/system/archive', 'system/archive', 'Folder', 1, 'system:archive:list', 5, 1);

-- 初始化角色菜单关联(管理员拥有所有菜单)
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6),
(1, 7), (1, 8), (1, 9), (1, 10), (1, 11),
(1, 12), (1, 13), (1, 14), (1, 15),
(1, 16), (1, 17), (1, 18), (1, 19),
(1, 20), (1, 21), (1, 22), (1, 23),
(1, 24), (1, 25), (1, 26), (1, 27), (1, 28), (1, 29);

-- 经理角色菜单
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(2, 1), (2, 2), (2, 3), (2, 4), (2, 5), (2, 6),
(2, 7), (2, 8), (2, 9), (2, 10),
(2, 12), (2, 13), (2, 14), (2, 15),
(2, 16), (2, 17), (2, 18), (2, 19),
(2, 20), (2, 21), (2, 22), (2, 23);

-- 普通员工角色菜单
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(3, 1), (3, 2), (3, 3), (3, 5),
(3, 7), (3, 8), (3, 10),
(3, 12), (3, 13), (3, 15),
(3, 16), (3, 17), (3, 18), (3, 19),
(3, 20), (3, 21), (3, 22);

-- 初始化考勤排班
INSERT INTO `attendance_schedule` (`id`, `schedule_name`, `start_time`, `end_time`, `late_minutes`, `early_minutes`, `work_days`, `status`) VALUES
(1, '标准工作制', '09:00:00', '18:00:00', 30, 30, '1,2,3,4,5', 1);

-- 初始化会议室
INSERT INTO `meeting_room` (`id`, `room_name`, `room_code`, `location`, `capacity`, `equipment`, `description`, `status`) VALUES
(1, '第一会议室', 'MR001', '3楼东侧', 10, '投影仪,白板,视频会议', '小型会议室', 1),
(2, '第二会议室', 'MR002', '3楼西侧', 20, '投影仪,白板,视频会议,音响', '中型会议室', 1),
(3, '大会议室', 'MR003', '5楼', 50, '投影仪,白板,视频会议,音响,麦克风', '大型会议室', 1);

-- 初始化审批流程
INSERT INTO `approval_process` (`id`, `process_name`, `process_code`, `process_type`, `description`, `status`) VALUES
(1, '请假审批', 'LEAVE', 1, '员工请假申请审批流程', 1),
(2, '加班审批', 'OVERTIME', 2, '员工加班申请审批流程', 1),
(3, '报销审批', 'EXPENSE', 3, '员工报销申请审批流程', 1),
(4, '出差审批', 'TRAVEL', 4, '员工出差申请审批流程', 1),
(5, '物资申领', 'SUPPLY', 5, '员工物资申领审批流程', 1);

-- 初始化审批节点(请假审批示例)
INSERT INTO `approval_node` (`id`, `process_id`, `node_name`, `node_order`, `approve_type`, `approver_ids`, `approve_rule`, `status`) VALUES
(1, 1, '部门经理审批', 1, 2, NULL, 1, 1),
(2, 1, '人事审批', 2, 1, '1', 1, 1);

-- 初始化默认管理员用户 (密码: 123456)
INSERT INTO `sys_user` (`id`, `username`, `password`, `name`, `avatar`, `phone`, `email`, `dept_id`, `position_id`, `status`, `sex`, `birthday`) VALUES
(1, 'admin', '$2a$10$Eqvwvkl.9sT37Gv7v.X4neBdY32X75G07eB3X1rQ42iBx75G07e', '系统管理员', NULL, '13800138000', 'admin@company.com', 1, 1, 1, 1, '1990-01-01');

-- 为管理员分配角色
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES
(1, 1);
