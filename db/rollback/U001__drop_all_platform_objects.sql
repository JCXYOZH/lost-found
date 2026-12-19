SET NAMES utf8mb4;

-- 仅用于已获授权的隔离测试库；按外键依赖逆序删除。
DROP TABLE IF EXISTS `user_browse_history`;
DROP TABLE IF EXISTS `operation_log`;
DROP TABLE IF EXISTS `ai_call_log`;
DROP TABLE IF EXISTS `ai_suggestion`;
DROP TABLE IF EXISTS `match_record`;
DROP TABLE IF EXISTS `report`;
DROP TABLE IF EXISTS `notice`;
DROP TABLE IF EXISTS `favorite`;
DROP TABLE IF EXISTS `comment`;
DROP TABLE IF EXISTS `claim`;
DROP TABLE IF EXISTS `item_image`;
DROP TABLE IF EXISTS `item`;
DROP TABLE IF EXISTS `campus_location`;
DROP TABLE IF EXISTS `category`;
DROP TABLE IF EXISTS `sys_user`;
DROP TABLE IF EXISTS `schema_migration`;
