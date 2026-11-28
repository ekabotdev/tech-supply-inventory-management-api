CREATE TABLE  product_prices(
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    product_id BIGINT NOT NULL ,
    amount DECIMAL(12,2) NOT NULL,
    created_at DATETIME NOT NULL ,
    updated_at DATETIME NOT NULL ,

    CONSTRAINT  fk_product_price_product
                   FOREIGN KEY (product_id) REFERENCES products(id)

);