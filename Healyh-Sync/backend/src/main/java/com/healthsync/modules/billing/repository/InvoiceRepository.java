package com.healthsync.modules.billing.repository;

import com.healthsync.modules.billing.entity.Invoice;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvoiceRepository extends JpaRepository<Invoice, UUID> {

    boolean existsByInvoiceNumber(String invoiceNumber);

    List<Invoice> findByPatientIdOrderByIssueDateDesc(UUID patientId);
}
