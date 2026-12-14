-- Скрипты из этого каталога выполняются только при инициализации пустого тома pgdata.

CREATE EXTENSION IF NOT EXISTS btree_gist;

CREATE SCHEMA IF NOT EXISTS booking;
CREATE SCHEMA IF NOT EXISTS inventory;
