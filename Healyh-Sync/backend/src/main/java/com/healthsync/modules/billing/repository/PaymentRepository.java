package com.healthsync.modules.billing.repository;

import com.healthsync.modules.billing.entity.Payment;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PaymentRepository extends JpaRepository<Payment, UUID> {

    boolean existsByPaymentNumber(String paymentNumber);

    List<Payment> findByInvoiceIdOrderByPaidAtDesc(UUID invoiceId);

    @Query("select coalesce(sum(p.amount), 0) from Payment p where p.status = :status "
            + "and p.paidAt between :start and :end")
    BigDecimal sumCapturedBetween(@Param("status") Payment.Status status,
                                  @Param("start") Instant start,
                                  @Param("end") Instant end);
}
