-- 创建汗蒸馆会员表
CREATE TABLE IF NOT EXISTS `sauna_member` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(50) NOT NULL COMMENT '会员姓名',
  `phone` varchar(11) NOT NULL COMMENT '手机号',
  `level` varchar(10) NOT NULL DEFAULT '普通' COMMENT '会员等级：普通/黄金/钻石',
  `expire` date NOT NULL COMMENT '到期时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_del` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_phone` (`phone`),
  KEY `idx_level` (`level`),
  KEY `idx_expire` (`expire`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='汗蒸馆会员表';

-- 插入测试数据
INSERT INTO `sauna_member` (`name`, `phone`, `level`, `expire`) VALUES
('李明', '13812345678', '黄金', '2024-12-31'),
('王芳', '13987654321', '普通', '2024-09-15'),
('赵强', '13711112222', '钻石', '2025-01-10'); 