-- 用户表
CREATE TABLE IF NOT EXISTS `sys_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `openid` varchar(64) NOT NULL COMMENT '微信OpenID',
  `nickname` varchar(64) DEFAULT NULL COMMENT '昵称',
  `avatar_url` varchar(255) DEFAULT NULL COMMENT '头像URL',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_openid` (`openid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 礼单表
CREATE TABLE IF NOT EXISTS `biz_ledger` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint(20) NOT NULL COMMENT '所属用户ID',
  `title` varchar(100) NOT NULL COMMENT '礼单标题',
  `event_date` date NOT NULL COMMENT '办事日期',
  `type` varchar(20) DEFAULT NULL COMMENT '类型(婚礼/白事/满月/乔迁/其他)',
  `total_amount` decimal(12,2) DEFAULT '0.00' COMMENT '总金额',
  `total_count` int(11) DEFAULT '0' COMMENT '总人数',
  `status` varchar(20) DEFAULT '0' COMMENT '状态(0-进行中 1-已归档)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='礼单表';

-- 礼金记录表
CREATE TABLE IF NOT EXISTS `biz_record` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `ledger_id` bigint(20) NOT NULL COMMENT '关联礼单ID',
  `guest_name` varchar(64) NOT NULL COMMENT '宾客姓名',
  `amount` decimal(12,2) NOT NULL COMMENT '礼金金额',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注(微信/现金/代礼)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_ledger_id` (`ledger_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='礼金记录表';
