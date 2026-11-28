package com.ekabotdev.techsupply.inventory.entity;

import com.ekabotdev.techsupply.common.BaseEntity;
import com.ekabotdev.techsupply.product.entity.Product;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "inventory")
@Getter
@Setter
public class Inventory extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", referencedColumnName = "id", nullable = false, unique = true)
    private Product product;

    @Min(value = 0, message = "Quantity on hand cannot be negative")
    @Column(name = "quantity_on_hand", nullable = false)
    private int quantityOnHand;

    @Min(value = 0, message = "Reorder level cannot be negative")
    @Column(name = "reorder_level", nullable = false)
    private int reorderLevel;
}
