ALTER TABLE categories
    MODIFY COLUMN name VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL;

ALTER TABLE categories
    ADD CONSTRAINT uk_categories_name UNIQUE (name);