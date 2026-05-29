-- SheWell local seed data.
-- Safe to re-run: rows are keyed by unique config_key values.

USE `she_well`;

INSERT INTO `system_config` (`config_key`, `config_value`, `remark`, `create_time`, `update_time`) VALUES
  ('app.name', 'SheWell', '应用名称', NOW(), NOW()),
  ('app.version', '1.0.0', '应用版本', NOW(), NOW()),
  ('ai.default_provider', 'deepseek', '默认 AI 服务提供商', NOW(), NOW()),
  ('ai.deepseek.model', 'deepseek-chat', 'DeepSeek 默认模型', NOW(), NOW()),
  ('ai.deepseek.temperature', '0.7', 'DeepSeek 温度参数', NOW(), NOW()),
  ('ai.deepseek.max_tokens', '2000', 'DeepSeek 最大输出 token', NOW(), NOW())
ON DUPLICATE KEY UPDATE
  `config_value` = VALUES(`config_value`),
  `remark` = VALUES(`remark`),
  `update_time` = NOW();

INSERT INTO `admin_user` (`username`, `password`, `nickname`, `status`) VALUES
  ('admin', '$2b$10$Xwe5KEy69.VoGbLZEYYwROBFULSabWn8Qh01QaAEhEmlfjqq.hpIS', '管理员', 1)
ON DUPLICATE KEY UPDATE `update_time` = NOW();
