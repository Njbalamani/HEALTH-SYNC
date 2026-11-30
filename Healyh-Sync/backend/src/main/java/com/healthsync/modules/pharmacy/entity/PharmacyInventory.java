package com.healthsync.modules.pharmacy.entity;

import com.healthsync.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "pharmacy_inventory", indexes = {
        @Index(name = "idx_inventory_sku", columnList = "sku", unique = true),
        @Index(name = "idx_inventory_category", columnList = "category_id"),
        @Index(name = "idx_inventory_stock", columnList = "quantity_on_hand, reorder_level")
})
public class PharmacyInventory extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", foreignKey = @ForeignKey(name = "fk_inventory_category"))
    private MedicineCategory category;

    @Column(name = "sku", nullable = false, unique = true, length = 50)
    private String sku;

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(name = "manufacturer", length = 150)
    private String manufacturer;

    @Column(name = "unit", nullable = false, length = 30)
    private String unit = "TABLET";

    @Column(name = "quantity_on_hand", nullable = false)
    private Integer quantityOnHand = 0;

    @Column(name = "reorder_level", nullable = false)
    private Integer reorderLevel = 0;

    @Column(name = "unit_cost", precision = 12, scale = 2)
    private BigDecimal unitCost;

    @Column(name = "selling_price", precision = 12, scale = 2)
    private BigDecimal sellingPrice;

    @Column(name = "storage_location", length = 100)
    private String storageLocation;

    @Column(name = "requires_prescription", nullable = false)
    private boolean requiresPrescription;

    @Column(name = "active", nullable = false)
    private boolean active = true;
}
