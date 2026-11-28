package com.ekabotdev.techsupply.stockmovement.entity;

import com.ekabotdev.techsupply.common.BaseEntity;
import com.ekabotdev.techsupply.inventory.entity.Inventory;
import com.ekabotdev.techsupply.user.entity.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "stock_movements")
public class StockMovement extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "inventory_id", referencedColumnName = "id", nullable = false)
    private Inventory inventory;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, name = "movement_type", length = 20)
    private StockMovementType movementType;

    @Min(value = 1, message = "Quantity cannot be a negative and less than 1")
    @Column(nullable = false)
    private int quantity;

    @Min(value = 0, message = "Previous quantity cannot be a negative")
    @Column(name = "previous_quantity", nullable = false)
    private int previousQuantity;

    @Min(value = 0, message = "New quantity cannot be a negative")
    @Column(name = "new_quantity", nullable = false)
    private int newQuantity;

    @Column(length = 100, nullable = false)
    private String reason;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "performed_by", referencedColumnName = "id", nullable = false)
    private User performedBy;
}
