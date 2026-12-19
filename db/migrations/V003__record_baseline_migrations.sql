SET NAMES utf8mb4;
INSERT INTO `schema_migration` (`version`, `description`, `checksum`)
VALUES ('V001', 'initial schema', NULL)
ON DUPLICATE KEY UPDATE `description` = VALUES(`description`);
INSERT INTO `schema_migration` (`version`, `description`, `checksum`)
VALUES ('V002', 'seed reference data', NULL)
ON DUPLICATE KEY UPDATE `description` = VALUES(`description`);
INSERT INTO `schema_migration` (`version`, `description`, `checksum`)
VALUES ('V003', 'record baseline migrations', NULL)
ON DUPLICATE KEY UPDATE `description` = VALUES(`description`);
