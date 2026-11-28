CREATE TABLE products(
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL  UNIQUE ,
    sku VARCHAR(100) NOT NULL UNIQUE ,
    description TEXT,
    category_id BIGINT NOT NULL ,
    status VARCHAR(20) NOT NULL,

                     CONSTRAINT fk_products_category
                     FOREIGN KEY (category_id) REFERENCES categories(id)
);