-- 插入模拟用户
INSERT INTO `sys_user` (`id`, `openid`, `nickname`, `avatar_url`) VALUES (1, 'mock_openid_123', '张三', 'https://thirdwx.qlogo.cn/mmopen/vi_32/POgEwh4mIHO4nibH0KlMECNjjGxQUq24ZEaGT4poC6icRiccVGKSyXwibcPq4BWmiaIGuG1icwxaQX6grC9VemZoJ8rg/132');

-- 插入模拟礼单
INSERT INTO `biz_ledger` (`id`, `user_id`, `title`, `event_date`, `type`, `total_amount`, `total_count`, `status`) VALUES 
(1, 1, '2026年儿子婚礼', '2026-05-01', '婚礼', 88800.00, 120, '0'),
(2, 1, '2025年父亲七十大寿', '2025-10-01', '寿宴', 56000.00, 80, '1');

-- 插入模拟礼金记录
INSERT INTO `biz_record` (`ledger_id`, `guest_name`, `amount`, `remark`) VALUES 
(1, '李四', 1000.00, '现金'),
(1, '王五', 800.00, '微信'),
(1, '赵六', 1200.00, '代礼'),
(2, '孙七', 500.00, '现金');
