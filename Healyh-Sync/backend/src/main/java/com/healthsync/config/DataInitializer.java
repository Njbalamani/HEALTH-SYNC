package com.healthsync.config;

import com.healthsync.modules.clinical.entity.Department;
import com.healthsync.modules.clinical.repository.DepartmentRepository;
import com.healthsync.modules.identity.entity.Role;
import com.healthsync.modules.identity.entity.User;
import com.healthsync.modules.identity.repository.UserRepository;
import com.healthsync.modules.inpatient.entity.HospitalBed;
import com.healthsync.modules.inpatient.entity.HospitalWard;
import com.healthsync.modules.inpatient.repository.HospitalBedRepository;
import com.healthsync.modules.inpatient.repository.HospitalWardRepository;
import com.healthsync.modules.laboratory.entity.LaboratoryTest;
import com.healthsync.modules.laboratory.repository.LaboratoryTestRepository;
import com.healthsync.modules.patient.entity.Patient;
import com.healthsync.modules.patient.repository.PatientRepository;
import com.healthsync.modules.pharmacy.entity.MedicineCategory;
import com.healthsync.modules.pharmacy.entity.PharmacyInventory;
import com.healthsync.modules.pharmacy.repository.MedicineCategoryRepository;
import com.healthsync.modules.pharmacy.repository.PharmacyInventoryRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("!test")
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final DepartmentRepository departmentRepository;
    private final PatientRepository patientRepository;
    private final LaboratoryTestRepository laboratoryTestRepository;
    private final HospitalWardRepository wardRepository;
    private final HospitalBedRepository bedRepository;
    private final MedicineCategoryRepository categoryRepository;
    private final PharmacyInventoryRepository inventoryRepository;

    @Value("${healthsync.bootstrap.admin-email}")
    private String adminEmail;

    @Value("${healthsync.bootstrap.admin-password}")
    private String adminPassword;

    @Value("${healthsync.bootstrap.admin-full-name}")
    private String adminFullName;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        seedUsers();
        seedDepartments();
        seedLaboratoryTests();
        seedWardsAndBeds();
        seedPharmacy();
    }

    private void seedUsers() {
        String passwordHash = passwordEncoder.encode(adminPassword);
        createUser(adminEmail.toLowerCase(Locale.ROOT), adminFullName, passwordHash,
                Set.of(Role.SUPER_ADMIN, Role.HOSPITAL_ADMIN), null);
        createUser("doctor@healthsync.local", "Dr. Morgan Lee", passwordHash, Set.of(Role.DOCTOR), null);
        createUser("nurse@healthsync.local", "Jordan Rivera", passwordHash, Set.of(Role.NURSE), null);
        createUser("reception@healthsync.local", "Avery Chen", passwordHash, Set.of(Role.RECEPTIONIST), null);
        createUser("pharmacy@healthsync.local", "Sam Patel", passwordHash, Set.of(Role.PHARMACIST), null);
        createUser("billing@healthsync.local", "Taylor Brooks", passwordHash, Set.of(Role.BILLING_OFFICER), null);

        Patient demoPatient = patientRepository.findByMrn("MRN-DEMO-0001").orElseGet(() -> {
            Patient patient = new Patient();
            patient.setMrn("MRN-DEMO-0001");
            patient.setFirstName("Demo");
            patient.setLastName("Patient");
            patient.setDateOfBirth(LocalDate.of(1990, 1, 1));
            patient.setGender(Patient.Gender.PREFER_NOT_TO_SAY);
            patient.setBloodType(Patient.BloodType.UNKNOWN);
            patient.setEmail("patient@healthsync.local");
            return patientRepository.save(patient);
        });
        createUser("patient@healthsync.local", "Demo Patient", passwordHash, Set.of(Role.PATIENT), demoPatient.getId());
    }

    private void createUser(String email, String fullName, String passwordHash, Set<Role> roles, java.util.UUID patientId) {
        if (userRepository.existsByEmail(email)) {
            return;
        }
        User user = new User();
        user.setEmail(email);
        user.setFullName(fullName);
        user.setPasswordHash(passwordHash);
        user.setRoles(roles);
        user.setPatientId(patientId);
        userRepository.save(user);
    }

    private void seedDepartments() {
        List.of("CARDIOLOGY|Cardiology", "NEUROLOGY|Neurology", "PEDIATRICS|Pediatrics",
                        "ORTHOPEDICS|Orthopedics", "EMERGENCY|Emergency Medicine",
                        "RADIOLOGY|Radiology", "GENERAL|General Medicine")
                .forEach(entry -> {
                    String[] parts = entry.split("\\|");
                    if (!departmentRepository.existsByCode(parts[0])) {
                        Department department = new Department();
                        department.setCode(parts[0]);
                        department.setName(parts[1]);
                        departmentRepository.save(department);
                    }
                });
    }

    private void seedLaboratoryTests() {
        List.of(
                new String[]{"CBC", "Complete Blood Count", "Hematology", "Blood", "25.00", "12"},
                new String[]{"BMP", "Basic Metabolic Panel", "Chemistry", "Blood", "35.00", "18"},
                new String[]{"LIPID", "Lipid Panel", "Chemistry", "Blood", "45.00", "24"},
                new String[]{"UA", "Urinalysis", "Urinalysis", "Urine", "18.00", "10"},
                new String[]{"TSH", "Thyroid Stimulating Hormone", "Endocrinology", "Blood", "55.00", "36"}
        ).forEach(entry -> {
            if (!laboratoryTestRepository.existsByCode(entry[0])) {
                LaboratoryTest test = new LaboratoryTest();
                test.setCode(entry[0]);
                test.setName(entry[1]);
                test.setCategory(entry[2]);
                test.setSampleType(entry[3]);
                test.setPrice(new BigDecimal(entry[4]));
                test.setTurnaroundHours(Integer.parseInt(entry[5]));
                laboratoryTestRepository.save(test);
            }
        });
    }

    private void seedWardsAndBeds() {
        List.of("ICU|Intensive Care Unit|3|FLOOR 3", "GEN|General Ward|2|FLOOR 2",
                        "ER|Emergency Observation|1|FLOOR 1", "PED|Pediatrics Ward|4|FLOOR 4")
                .forEach(entry -> {
                    String[] parts = entry.split("\\|");
                    if (wardRepository.existsByCode(parts[0])) {
                        return;
                    }
                    HospitalWard ward = new HospitalWard();
                    ward.setCode(parts[0]);
                    ward.setName(parts[1]);
                    ward.setFloor(parts[2]);
                    ward.setCapacity(8);
                    HospitalWard saved = wardRepository.save(ward);
                    for (int index = 1; index <= 8; index++) {
                        HospitalBed bed = new HospitalBed();
                        bed.setWard(saved);
                        bed.setBedNumber(String.format("%s-%02d", parts[0], index));
                        bed.setBedType(parts[0].equals("ICU")
                                ? HospitalBed.BedType.ICU : HospitalBed.BedType.STANDARD);
                        bed.setStatus(HospitalBed.BedStatus.AVAILABLE);
                        bedRepository.save(bed);
                    }
                });
    }

    private void seedPharmacy() {
        MedicineCategory category = categoryRepository.findByCode("ANALGESIC").orElseGet(() -> {
            MedicineCategory created = new MedicineCategory();
            created.setCode("ANALGESIC");
            created.setName("Analgesics");
            return categoryRepository.save(created);
        });
        List.of("MED-001|Acetaminophen 500mg|Analgesic tablet|60|25|4.50|6.00",
                        "MED-002|Ibuprofen 400mg|Analgesic tablet|40|20|5.25|7.00",
                        "MED-003|Amoxicillin 500mg|Antibiotic capsule|30|15|8.00|10.50",
                        "MED-004|Vitamin D3 1000IU|Vitamin tablet|90|30|3.00|4.25")
                .forEach(entry -> {
                    String[] parts = entry.split("\\|");
                    if (inventoryRepository.existsBySku(parts[0])) {
                        return;
                    }
                    PharmacyInventory item = new PharmacyInventory();
                    item.setSku(parts[0]);
                    item.setName(parts[1]);
                    item.setManufacturer(parts[2]);
                    item.setCategory(category);
                    item.setUnit("TABLET");
                    item.setQuantityOnHand(Integer.parseInt(parts[3]));
                    item.setReorderLevel(Integer.parseInt(parts[4]));
                    item.setUnitCost(new BigDecimal(parts[5]));
                    item.setSellingPrice(new BigDecimal(parts[6]));
                    item.setStorageLocation("PHARMACY-A");
                    item.setRequiresPrescription(parts[0].equals("MED-003"));
                    inventoryRepository.save(item);
                });
    }
}
