CREATE TABLE inventory (
                           id BIGINT PRIMARY KEY AUTO_INCREMENT,
                           product_id BIGINT NOT NULL UNIQUE,
                           quantity_on_hand INT NOT NULL DEFAULT 0,
                           reorder_level INT NOT NULL DEFAULT 0,
                           created_at DATETIME NOT NULL,
                           updated_at DATETIME NOT NULL,

                           CONSTRAINT fk_inventory_product
                               FOREIGN KEY (product_id) REFERENCES products(id),

                           CONSTRAINT chk_inventory_quantity
                               CHECK (quantity_on_hand >= 0),

                           CONSTRAINT chk_inventory_reorder_level
                               CHECK (reorder_level >= 0)
);