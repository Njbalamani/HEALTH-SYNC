package com.healthsync.modules.pharmacy.repository;

import com.healthsync.modules.pharmacy.entity.PharmacyInventory;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PharmacyInventoryRepository extends JpaRepository<PharmacyInventory, UUID> {

    boolean existsBySku(String sku);

    @Query("select i from PharmacyInventory i where i.active = true and i.quantityOnHand <= i.reorderLevel")
    List<PharmacyInventory> findReorderAlerts();

    @Query("select count(i) from PharmacyInventory i where i.active = true and i.quantityOnHand <= i.reorderLevel")
    long countReorderAlerts();
}
