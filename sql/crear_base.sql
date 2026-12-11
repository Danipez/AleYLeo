CREATE DATABASE IF NOT EXISTS aleyleo CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'aleyleo'@'localhost' IDENTIFIED BY 'ArtesaniaLocal2026!';
GRANT ALL PRIVILEGES ON aleyleo.* TO 'aleyleo'@'localhost';
