package com.healthsync.modules.pharmacy.service;

import com.healthsync.common.ApiException;
import com.healthsync.modules.audit.service.Auditable;
import com.healthsync.modules.clinical.repository.DoctorRepository;
import com.healthsync.modules.identity.entity.Role;
import com.healthsync.modules.notifications.entity.Notification;
import com.healthsync.modules.notifications.service.NotificationService;
import com.healthsync.modules.patient.repository.PatientRepository;
import com.healthsync.modules.pharmacy.entity.DispensingRecord;
import com.healthsync.modules.pharmacy.entity.MedicineBatch;
import com.healthsync.modules.pharmacy.entity.MedicineCategory;
import com.healthsync.modules.pharmacy.entity.PharmacyInventory;
import com.healthsync.modules.pharmacy.entity.Prescription;
import com.healthsync.modules.pharmacy.repository.DispensingRecordRepository;
import com.healthsync.modules.pharmacy.repository.MedicineBatchRepository;
import com.healthsync.modules.pharmacy.repository.MedicineCategoryRepository;
import com.healthsync.modules.pharmacy.repository.PharmacyInventoryRepository;
import com.healthsync.modules.pharmacy.repository.PrescriptionRepository;
import com.healthsync.security.SecurityUtils;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PharmacyService {

    private final PharmacyInventoryRepository inventoryRepository;
    private final MedicineCategoryRepository categoryRepository;
    private final MedicineBatchRepository batchRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final DispensingRecordRepository dispensingRecordRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final NotificationService notificationService;
    private final SecurityUtils securityUtils;

    @Transactional(readOnly = true)
    public List<Map<String, Object>> inventory() {
        return inventoryRepository.findAll().stream().map(this::toMap).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Object> get(UUID id) {
        return toMap(findInventory(id));
    }

    @Auditable(action = "INVENTORY_CREATE", entityType = "PHARMACY_INVENTORY")
    @Transactional
    public Map<String, Object> create(Map<String, Object> body) {
        requirePharmacyRole();
        PharmacyInventory inventory = new PharmacyInventory();
        apply(inventory, body);
        if (inventoryRepository.existsBySku(inventory.getSku())) {
            throw ApiException.conflict("SKU already exists");
        }
        return toMap(inventoryRepository.save(inventory));
    }

    @Auditable(action = "INVENTORY_UPDATE", entityType = "PHARMACY_INVENTORY")
    @Transactional
    public Map<String, Object> update(UUID id, Map<String, Object> body) {
        requirePharmacyRole();
        PharmacyInventory inventory = findInventory(id);
        apply(inventory, body);
        return toMap(inventoryRepository.save(inventory));
    }

    @Transactional
    public Map<String, Object> adjustStock(UUID id, int delta) {
        requirePharmacyRole();
        PharmacyInventory inventory = findInventory(id);
        int updated = inventory.getQuantityOnHand() + delta;
        if (updated < 0) {
            throw ApiException.badRequest("Stock cannot be negative");
        }
        inventory.setQuantityOnHand(updated);
        inventoryRepository.save(inventory);
        return toMap(inventory);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> reorderAlerts() {
        return inventoryRepository.findReorderAlerts().stream().map(this::toMap).toList();
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> expiringBatches(int days) {
        LocalDate cutoff = LocalDate.now().plusDays(days);
        return batchRepository.findByExpiryDateBefore(cutoff).stream().map(batch -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", batch.getId());
            map.put("inventoryId", batch.getInventory().getId());
            map.put("medicine", batch.getInventory().getName());
            map.put("batchNumber", batch.getBatchNumber());
            map.put("expiryDate", batch.getExpiryDate());
            map.put("quantity", batch.getQuantity());
            return map;
        }).toList();
    }

    @Transactional
    public Map<String, Object> createBatch(Map<String, Object> body) {
        requirePharmacyRole();
        MedicineBatch batch = new MedicineBatch();
        batch.setInventory(findInventory(uuid(body.get("inventoryId"))));
        batch.setBatchNumber(required(body, "batchNumber"));
        batch.setExpiryDate(LocalDate.parse(required(body, "expiryDate")));
        batch.setQuantity(intValue(body.get("quantity")));
        batch.setReceivedAt(Instant.now());
        MedicineBatch saved = batchRepository.save(batch);
        return Map.of("id", saved.getId(), "batchNumber", saved.getBatchNumber());
    }

    @Transactional
    public Map<String, Object> createPrescription(Map<String, Object> body) {
        securityUtils.requireAnyRole(Role.DOCTOR, Role.NURSE, Role.SUPER_ADMIN, Role.HOSPITAL_ADMIN);
        String number;
        do {
            number = com.healthsync.common.NumberGenerator.generate("RX");
        } while (prescriptionRepository.existsByPrescriptionNumber(number));
        Prescription prescription = new Prescription();
        prescription.setPrescriptionNumber(number);
        prescription.setPatient(patientRepository.findById(uuid(body.get("patientId")))
                .orElseThrow(() -> ApiException.notFound("Patient not found")));
        Object doctorId = body.get("doctorId");
        if (doctorId != null) {
            prescription.setDoctor(doctorRepository.findById(uuid(doctorId))
                    .orElseThrow(() -> ApiException.notFound("Doctor not found")));
        }
        prescription.setInstructions((String) body.get("instructions"));
        prescription.setPrescribedAt(Instant.now());
        Prescription saved = prescriptionRepository.save(prescription);
        return Map.of("id", saved.getId(), "prescriptionNumber", saved.getPrescriptionNumber(),
                "status", saved.getStatus().name());
    }

    @Auditable(action = "MEDICINE_DISPENSE", entityType = "DISPENSING_RECORD")
    @Transactional
    public Map<String, Object> dispense(Map<String, Object> body) {
        requirePharmacyRole();
        Prescription prescription = prescriptionRepository.findById(uuid(body.get("prescriptionId")))
                .orElseThrow(() -> ApiException.notFound("Prescription not found"));
        if (prescription.getStatus() == Prescription.Status.CANCELLED
                || prescription.getStatus() == Prescription.Status.DISPENSED) {
            throw ApiException.badRequest("Prescription is not available for dispensing");
        }
        PharmacyInventory inventory = findInventory(uuid(body.get("inventoryId")));
        int quantity = intValue(body.get("quantity"));
        if (quantity <= 0 || inventory.getQuantityOnHand() < quantity) {
            throw ApiException.badRequest("Requested quantity is not available");
        }
        if (inventory.isRequiresPrescription() && prescription.getStatus() != Prescription.Status.ACTIVE
                && prescription.getStatus() != Prescription.Status.PARTIALLY_DISPENSED) {
            throw ApiException.badRequest("Valid prescription required");
        }
        List<MedicineBatch> batches = batchRepository.findByInventoryIdOrderByExpiryDateAsc(inventory.getId())
                .stream().filter(batch -> batch.getQuantity() > 0
                        && !batch.getExpiryDate().isBefore(LocalDate.now())).toList();
        int remaining = quantity;
        for (MedicineBatch batch : batches) {
            if (remaining == 0) {
                break;
            }
            int used = Math.min(remaining, batch.getQuantity());
            batch.setQuantity(batch.getQuantity() - used);
            remaining -= used;
            batchRepository.save(batch);
        }
        if (remaining > 0) {
            throw ApiException.badRequest("No valid non-expired batch stock available");
        }
        inventory.setQuantityOnHand(inventory.getQuantityOnHand() - quantity);
        inventoryRepository.save(inventory);
        DispensingRecord record = new DispensingRecord();
        record.setPrescription(prescription);
        record.setInventory(inventory);
        record.setPatient(prescription.getPatient());
        record.setDispensedBy(securityUtils.currentUser());
        record.setQuantity(quantity);
        record.setDispensedAt(Instant.now());
        dispensingRecordRepository.save(record);
        prescription.setStatus(Prescription.Status.DISPENSED);
        prescriptionRepository.save(prescription);
        if (inventory.getQuantityOnHand() <= inventory.getReorderLevel()) {
            notificationService.create(securityUtils.currentUser().getEmail(), Notification.Type.PHARMACY_STOCK,
                    "Reorder alert", inventory.getName() + " is at or below reorder level", inventory.getId(),
                    "/pharmacy");
        }
        return Map.of("id", record.getId(), "medicine", inventory.getName(), "quantity", quantity);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> dispensingHistory(UUID patientId) {
        return dispensingRecordRepository.findByPatientIdOrderByDispensedAtDesc(patientId).stream().map(record -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", record.getId());
            map.put("patientId", record.getPatient().getId());
            map.put("medicine", record.getInventory().getName());
            map.put("quantity", record.getQuantity());
            map.put("dispensedAt", record.getDispensedAt());
            return map;
        }).toList();
    }

    private PharmacyInventory findInventory(UUID id) {
        return inventoryRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Inventory item not found"));
    }

    private void apply(PharmacyInventory inventory, Map<String, Object> body) {
        Object categoryId = body.get("categoryId");
        if (categoryId != null) {
            inventory.setCategory(categoryRepository.findById(uuid(categoryId))
                    .orElseThrow(() -> ApiException.notFound("Category not found")));
        } else {
            Object category = body.get("category");
            if (category != null && !category.toString().isBlank()) {
                String label = category.toString().trim();
                inventory.setCategory(categoryRepository.findAll().stream()
                        .filter(candidate -> label.equalsIgnoreCase(candidate.getName())
                                || label.equalsIgnoreCase(candidate.getCode())
                                || label.equalsIgnoreCase(categoryLabel(candidate)))
                        .findFirst()
                        .orElseThrow(() -> ApiException.notFound("Category not found")));
            }
        }
        inventory.setSku(required(body, "sku"));
        inventory.setName(required(body, "name"));
        inventory.setManufacturer((String) body.get("manufacturer"));
        Object unit = body.get("unit");
        inventory.setUnit(unit == null ? "TABLET" : unit.toString());
        Object quantity = body.get("quantityOnHand");
        if (quantity == null) {
            quantity = body.get("quantity");
        }
        if (quantity != null) {
            inventory.setQuantityOnHand(intValue(quantity));
        }
        Object reorderLevel = body.get("reorderLevel");
        if (reorderLevel != null) {
            inventory.setReorderLevel(intValue(reorderLevel));
        }
        Object unitCost = body.get("unitCost");
        if (unitCost != null) {
            inventory.setUnitCost(new BigDecimal(unitCost.toString()));
        }
        Object sellingPrice = body.get("sellingPrice");
        if (sellingPrice != null) {
            inventory.setSellingPrice(new BigDecimal(sellingPrice.toString()));
        }
        inventory.setStorageLocation((String) body.get("storageLocation"));
        inventory.setRequiresPrescription(Boolean.TRUE.equals(body.get("requiresPrescription")));
    }

    private Map<String, Object> toMap(PharmacyInventory inventory) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", inventory.getId());
        map.put("sku", inventory.getSku());
        map.put("name", inventory.getName());
        map.put("manufacturer", inventory.getManufacturer());
        map.put("unit", inventory.getUnit());
        map.put("quantityOnHand", inventory.getQuantityOnHand());
        map.put("reorderLevel", inventory.getReorderLevel());
        map.put("unitCost", inventory.getUnitCost());
        map.put("sellingPrice", inventory.getSellingPrice());
        map.put("storageLocation", inventory.getStorageLocation());
        map.put("requiresPrescription", inventory.isRequiresPrescription());
        map.put("categoryId", inventory.getCategory() == null ? null : inventory.getCategory().getId());
        map.put("categoryName", inventory.getCategory() == null ? null : inventory.getCategory().getName());
        map.put("category", inventory.getCategory() == null ? null : categoryLabel(inventory.getCategory()));
        map.put("lowStock", inventory.getQuantityOnHand() <= inventory.getReorderLevel());
        map.put("quantity", inventory.getQuantityOnHand());
        map.put("expiryDate", earliestExpiryDate(inventory));
        String stockStatus = stockStatus(inventory);
        map.put("status", stockStatus);
        map.put("statusDisplay", stockStatus);
        map.put("unitDisplay", unitLabel(inventory.getUnit()));
        return map;
    }

    private String categoryLabel(MedicineCategory category) {
        String code = category.getCode() == null ? null
                : category.getCode().trim().replace('-', '_').replace(' ', '_').toUpperCase();
        if (code == null || code.isBlank()) {
            return category.getName();
        }
        return switch (code) {
            case "CONSUMABLE", "CONSUMABLES" -> "Consumables";
            case "SURGICAL" -> "Surgical";
            case "WOUND_CARE", "WOUNDCARE" -> "Wound Care";
            case "DEVICE", "DEVICES" -> "Devices";
            case "FLUID", "FLUIDS" -> "Fluids";
            case "PPE" -> "PPE";
            default -> category.getName();
        };
    }

    private String unitLabel(String unit) {
        if (unit == null || unit.isBlank()) {
            return null;
        }
        return switch (unit.trim().toUpperCase()) {
            case "TABLET", "TABLETS", "UNIT", "UNITS", "EA", "EACH" -> "units";
            case "BOX", "BOXES" -> "boxes";
            case "PACK", "PACKS" -> "packs";
            case "CASE", "CASES" -> "cases";
            default -> unit;
        };
    }

    private String stockStatus(PharmacyInventory inventory) {
        int quantity = inventory.getQuantityOnHand() == null ? 0 : inventory.getQuantityOnHand();
        int reorderLevel = inventory.getReorderLevel() == null ? 0 : inventory.getReorderLevel();
        if (quantity <= reorderLevel / 2) {
            return "Critical";
        }
        if (quantity <= reorderLevel) {
            return "Low Stock";
        }
        return "In Stock";
    }

    private String earliestExpiryDate(PharmacyInventory inventory) {
        if (inventory.getId() == null) {
            return null;
        }
        return batchRepository.findByInventoryIdOrderByExpiryDateAsc(inventory.getId()).stream()
                .map(MedicineBatch::getExpiryDate)
                .filter(date -> date != null)
                .findFirst()
                .map(LocalDate::toString)
                .orElse(null);
    }

    private void requirePharmacyRole() {
        securityUtils.requireAnyRole(Role.PHARMACIST, Role.SUPER_ADMIN, Role.HOSPITAL_ADMIN);
    }

    private UUID uuid(Object value) {
        if (value == null) {
            throw ApiException.badRequest("Identifier is required");
        }
        try {
            return UUID.fromString(value.toString());
        } catch (IllegalArgumentException exception) {
            throw ApiException.badRequest("Invalid identifier");
        }
    }

    private String required(Map<String, Object> body, String key) {
        Object value = body.get(key);
        if (value == null || value.toString().isBlank()) {
            throw ApiException.badRequest(key + " is required");
        }
        return value.toString();
    }

    private int intValue(Object value) {
        try {
            return Integer.parseInt(value.toString());
        } catch (NumberFormatException exception) {
            throw ApiException.badRequest("Invalid numeric value");
        }
    }
}
