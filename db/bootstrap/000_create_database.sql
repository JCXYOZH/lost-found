-- 创建拾光平台数据库。
-- 不在本脚本中创建低权限应用账号；应用账号与密钥在部署配置阶段单独管理。
CREATE DATABASE IF NOT EXISTS `lost_found`
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;
