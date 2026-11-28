package com.ekabotdev.techsupply.productprice.repository;

import com.ekabotdev.techsupply.productprice.entity.ProductPrice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductPriceRepository extends JpaRepository<ProductPrice, Long> {

    List<ProductPrice> findByProductIdOrderByCreatedAtDescIdDesc(Long productId);

    Optional<ProductPrice> findFirstByProductIdOrderByCreatedAtDescIdDesc(
            Long productId
    );
}
