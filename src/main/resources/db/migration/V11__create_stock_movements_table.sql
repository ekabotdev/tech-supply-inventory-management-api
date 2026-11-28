CREATE TABLE stock_movements(
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    inventory_id BIGINT NOT NULL ,
    movement_type VARCHAR(20) NOT NULL ,
    quantity INT NOT NULL ,
    previous_quantity INT NOT NULL ,
    new_quantity INT NOT NULL ,
    reason VARCHAR(100) NOT NULL ,
    performed_by BIGINT NOT NULL ,
    created_at DATETIME NOT NULL ,
    updated_at DATETIME NOT NULL,


    CONSTRAINT fk_stock_movement_inventory
                            FOREIGN KEY  (inventory_id) REFERENCES inventory(id)
                            ON DELETE RESTRICT ,

    CONSTRAINT fk_stock_movement_user
                            FOREIGN KEY (performed_by) REFERENCES users(id)
                            ON DELETE RESTRICT ,

    CONSTRAINT chk_stock_movement_quantity
                            CHECK ( quantity > 0 ),

    CONSTRAINT chk_stock_movement_previous_quantity
                            CHECK ( previous_quantity >= 0 ),

    CONSTRAINT chk_stock_movement_new_quantity
                            CHECK ( new_quantity >= 0 )

);