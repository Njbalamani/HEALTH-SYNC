package com.healthsync.modules.billing.service;

import com.healthsync.common.ApiException;
import com.healthsync.common.NumberGenerator;
import com.healthsync.modules.audit.service.Auditable;
import com.healthsync.modules.billing.entity.Invoice;
import com.healthsync.modules.billing.entity.InvoiceLineItem;
import com.healthsync.modules.billing.entity.Payment;
import com.healthsync.modules.billing.repository.InvoiceLineItemRepository;
import com.healthsync.modules.billing.repository.InvoiceRepository;
import com.healthsync.modules.billing.repository.PaymentRepository;
import com.healthsync.modules.clinical.repository.AppointmentRepository;
import com.healthsync.modules.identity.entity.Role;
import com.healthsync.modules.notifications.entity.Notification;
import com.healthsync.modules.notifications.service.NotificationService;
import com.healthsync.modules.patient.repository.PatientRepository;
import com.healthsync.security.SecurityUtils;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BillingService {

    private final InvoiceRepository invoiceRepository;
    private final InvoiceLineItemRepository lineItemRepository;
    private final PaymentRepository paymentRepository;
    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;
    private final NotificationService notificationService;
    private final SecurityUtils securityUtils;

    @Value("${healthsync.payments.sandbox-only}")
    private boolean sandboxOnly;

    public BillingService(InvoiceRepository invoiceRepository, InvoiceLineItemRepository lineItemRepository,
                          PaymentRepository paymentRepository, PatientRepository patientRepository,
                          AppointmentRepository appointmentRepository, NotificationService notificationService,
                          SecurityUtils securityUtils) {
        this.invoiceRepository = invoiceRepository;
        this.lineItemRepository = lineItemRepository;
        this.paymentRepository = paymentRepository;
        this.patientRepository = patientRepository;
        this.appointmentRepository = appointmentRepository;
        this.notificationService = notificationService;
        this.securityUtils = securityUtils;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> invoices(UUID patientId) {
        List<Invoice> invoices = patientId == null
                ? invoiceRepository.findAll()
                : invoiceRepository.findByPatientIdOrderByIssueDateDesc(requireAccessiblePatient(patientId));
        return invoices.stream().map(this::toMap).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Object> get(UUID id) {
        Invoice invoice = findInvoice(id);
        securityUtils.requirePatientAccess(invoice.getPatient().getId());
        Map<String, Object> map = toMap(invoice);
        map.put("lineItems", lineItemRepository.findByInvoiceId(id).stream().map(this::toLineMap).toList());
        map.put("payments", paymentRepository.findByInvoiceIdOrderByPaidAtDesc(id).stream()
                .map(this::toPaymentMap).toList());
        return map;
    }

    @Auditable(action = "INVOICE_CREATE", entityType = "INVOICE")
    @Transactional
    public Map<String, Object> create(Map<String, Object> body) {
        securityUtils.requireAnyRole(Role.BILLING_OFFICER, Role.SUPER_ADMIN, Role.HOSPITAL_ADMIN);
        UUID patientId = resolvePatientId(body);
        String number = resolveInvoiceNumber(body);
        Invoice invoice = new Invoice();
        invoice.setInvoiceNumber(number);
        invoice.setPatient(patientRepository.findById(patientId)
                .orElseThrow(() -> ApiException.notFound("Patient not found")));
        Object appointmentId = body.get("appointmentId");
        if (appointmentId != null) {
            invoice.setAppointment(appointmentRepository.findById(uuid(appointmentId))
                    .orElseThrow(() -> ApiException.notFound("Appointment not found")));
        }
        Object issueDate = body.get("issueDate");
        if (issueDate == null) {
            issueDate = body.get("issuedAt");
        }
        invoice.setIssueDate(issueDate == null ? LocalDate.now() : LocalDate.parse(issueDate.toString()));
        Object dueDate = body.get("dueDate");
        invoice.setDueDate(dueDate == null ? null : LocalDate.parse(dueDate.toString()));
        invoice.setCurrency(body.get("currency") == null ? "USD" : body.get("currency").toString());
        invoice.setNotes((String) body.get("notes"));
        Object status = body.get("status");
        invoice.setStatus(status == null ? Invoice.Status.ISSUED : invoiceStatusValue(status));
        Object rawItems = body.get("items");
        List<Map<String, Object>> items = rawItems == null && body.get("amount") != null
                ? List.of()
                : items(rawItems);
        BigDecimal subtotal = BigDecimal.ZERO;
        for (Map<String, Object> item : items) {
            InvoiceLineItem line = new InvoiceLineItem();
            line.setInvoice(invoice);
            line.setCategory(InvoiceLineItem.Category.valueOf(required(item, "category")));
            line.setDescription(required(item, "description"));
            int quantity = item.get("quantity") == null ? 1 : Integer.parseInt(item.get("quantity").toString());
            BigDecimal unitPrice = new BigDecimal(required(item, "unitPrice"));
            line.setQuantity(quantity);
            line.setUnitPrice(unitPrice);
            line.setAmount(unitPrice.multiply(BigDecimal.valueOf(quantity)));
            Object referenceId = item.get("referenceId");
            if (referenceId != null) {
                line.setReferenceId(uuid(referenceId));
            }
            subtotal = subtotal.add(line.getAmount());
            lineItemRepository.save(line);
        }
        if (items.isEmpty()) {
            subtotal = decimalValue(body.get("amount"), "amount");
        }
        BigDecimal tax = decimalValue(body.get("taxAmount"), "taxAmount");
        BigDecimal discount = decimalValue(body.get("discountAmount"), "discountAmount");
        invoice.setSubtotal(subtotal);
        invoice.setTaxAmount(tax);
        invoice.setDiscountAmount(discount);
        invoice.setTotalAmount(subtotal.add(tax).subtract(discount));
        Invoice saved = invoiceRepository.save(invoice);
        notify(saved.getPatient().getEmail(), "Invoice issued",
                "Invoice " + saved.getInvoiceNumber() + " has been issued", saved.getId());
        return toMap(saved);
    }

    @Auditable(action = "PAYMENT_RECORD", entityType = "PAYMENT")
    @Transactional
    public Map<String, Object> recordPayment(Map<String, Object> body) {
        securityUtils.requireAnyRole(Role.BILLING_OFFICER, Role.SUPER_ADMIN, Role.HOSPITAL_ADMIN);
        Invoice invoice = findInvoice(uuid(body.get("invoiceId")));
        Object gateway = body.get("gateway");
        if (sandboxOnly && gateway != null && !"SANDBOX".equalsIgnoreCase(gateway.toString())) {
            throw ApiException.badRequest("Only sandbox payment gateways are supported");
        }
        String number;
        do {
            number = NumberGenerator.generate("PAY");
        } while (paymentRepository.existsByPaymentNumber(number));
        Payment payment = new Payment();
        payment.setPaymentNumber(number);
        payment.setInvoice(invoice);
        payment.setRecordedBy(securityUtils.currentUser());
        payment.setAmount(new BigDecimal(required(body, "amount")));
        payment.setMethod(Payment.Method.valueOf(required(body, "method")));
        payment.setStatus(Payment.Status.CAPTURED);
        payment.setTransactionRef((String) body.get("transactionRef"));
        payment.setGateway("SANDBOX");
        payment.setPaidAt(Instant.now());
        Payment saved = paymentRepository.save(payment);
        BigDecimal paid = invoice.getPaidAmount().add(saved.getAmount());
        invoice.setPaidAmount(paid);
        invoice.setStatus(paid.compareTo(invoice.getTotalAmount()) >= 0
                ? Invoice.Status.PAID : Invoice.Status.PARTIALLY_PAID);
        invoiceRepository.save(invoice);
        notify(invoice.getPatient().getEmail(), "Payment recorded",
                "Payment for invoice " + invoice.getInvoiceNumber() + " was recorded", invoice.getId());
        return toPaymentMap(saved);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> payments(UUID patientId) {
        if (patientId == null) {
            return paymentRepository.findAll().stream().map(this::toPaymentMap).toList();
        }
        requireAccessiblePatient(patientId);
        return invoiceRepository.findByPatientIdOrderByIssueDateDesc(patientId).stream()
                .flatMap(invoice -> paymentRepository.findByInvoiceIdOrderByPaidAtDesc(invoice.getId()).stream())
                .map(this::toPaymentMap).toList();
    }

    private UUID requireAccessiblePatient(UUID patientId) {
        securityUtils.requirePatientAccess(patientId);
        return patientId;
    }

    private Invoice findInvoice(UUID id) {
        return invoiceRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Invoice not found"));
    }

    private void notify(String recipient, String title, String message, UUID id) {
        if (recipient != null && !recipient.isBlank()) {
            notificationService.create(recipient, Notification.Type.BILLING, title, message, id, "/billing");
        }
    }

    private Map<String, Object> toMap(Invoice invoice) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", invoice.getId());
        map.put("invoiceNumber", invoice.getInvoiceNumber());
        map.put("patientId", invoice.getPatient().getId());
        map.put("patientName", fullName(invoice.getPatient().getFirstName(), invoice.getPatient().getLastName()));
        String status = invoiceStatusLabel(invoice.getStatus());
        map.put("status", status);
        map.put("statusDisplay", status);
        map.put("statusCode", invoice.getStatus() == null ? null : invoice.getStatus().name());
        map.put("issueDate", invoice.getIssueDate());
        map.put("issuedAt", invoice.getIssueDate() == null ? null : invoice.getIssueDate().toString());
        map.put("dueDate", invoice.getDueDate());
        map.put("subtotal", invoice.getSubtotal());
        map.put("taxAmount", invoice.getTaxAmount());
        map.put("discountAmount", invoice.getDiscountAmount());
        map.put("totalAmount", invoice.getTotalAmount());
        map.put("amount", invoice.getTotalAmount());
        map.put("paidAmount", invoice.getPaidAmount());
        map.put("currency", invoice.getCurrency());
        map.put("method", invoiceMethod(invoice.getId()));
        return map;
    }

    private String invoiceStatusLabel(Invoice.Status status) {
        if (status == null) {
            return null;
        }
        return switch (status) {
            case DRAFT, ISSUED, PARTIALLY_PAID -> "Pending";
            case PAID -> "Paid";
            case OVERDUE -> "Overdue";
            case CANCELLED -> "Cancelled";
        };
    }

    private Invoice.Status invoiceStatusValue(Object value) {
        String label = value.toString().trim();
        try {
            return Invoice.Status.valueOf(label.toUpperCase());
        } catch (IllegalArgumentException ignored) {
            return switch (label.toLowerCase()) {
                case "pending" -> Invoice.Status.ISSUED;
                case "paid" -> Invoice.Status.PAID;
                case "overdue" -> Invoice.Status.OVERDUE;
                default -> throw ApiException.badRequest("Invalid status");
            };
        }
    }

    private String invoiceMethod(UUID invoiceId) {
        if (invoiceId == null) {
            return null;
        }
        return paymentRepository.findByInvoiceIdOrderByPaidAtDesc(invoiceId).stream()
                .map(Payment::getMethod)
                .filter(method -> method != null)
                .findFirst()
                .map(this::paymentMethodLabel)
                .orElse(null);
    }

    private String paymentMethodLabel(Payment.Method method) {
        return switch (method) {
            case CARD -> "Card";
            case INSURANCE -> "Insurance";
            case BANK_TRANSFER -> "Bank Transfer";
            case CASH -> "Cash";
            case SANDBOX_GATEWAY -> "Sandbox Gateway";
        };
    }

    private UUID resolvePatientId(Map<String, Object> body) {
        Object patientId = body.get("patientId");
        if (patientId != null) {
            return uuid(patientId);
        }
        Object patientName = body.get("patientName");
        if (patientName == null || patientName.toString().isBlank()) {
            throw ApiException.badRequest("Identifier is required");
        }
        String name = patientName.toString().trim();
        var matches = patientRepository.findAll().stream()
                .filter(patient -> name.equalsIgnoreCase(
                        fullName(patient.getFirstName(), patient.getLastName())))
                .toList();
        if (matches.size() != 1) {
            throw ApiException.badRequest("Patient name is ambiguous or not found");
        }
        return matches.get(0).getId();
    }

    private String resolveInvoiceNumber(Map<String, Object> body) {
        Object invoiceNumber = body.get("invoiceNumber");
        if (invoiceNumber != null && !invoiceNumber.toString().isBlank()) {
            String number = invoiceNumber.toString().trim();
            if (invoiceRepository.existsByInvoiceNumber(number)) {
                throw ApiException.conflict("Invoice number already exists");
            }
            return number;
        }
        String number;
        do {
            number = NumberGenerator.generate("INV");
        } while (invoiceRepository.existsByInvoiceNumber(number));
        return number;
    }

    private String fullName(String firstName, String lastName) {
        String first = firstName == null ? "" : firstName.trim();
        String last = lastName == null ? "" : lastName.trim();
        if (first.isEmpty()) {
            return last.isEmpty() ? null : last;
        }
        return last.isEmpty() ? first : first + " " + last;
    }

    private BigDecimal decimalValue(Object value, String key) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        try {
            return new BigDecimal(value.toString().replace(",", "").trim());
        } catch (NumberFormatException exception) {
            throw ApiException.badRequest("Invalid " + key);
        }
    }

    private Map<String, Object> toLineMap(InvoiceLineItem item) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", item.getId());
        map.put("category", item.getCategory().name());
        map.put("description", item.getDescription());
        map.put("quantity", item.getQuantity());
        map.put("unitPrice", item.getUnitPrice());
        map.put("amount", item.getAmount());
        return map;
    }

    private Map<String, Object> toPaymentMap(Payment payment) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", payment.getId());
        map.put("paymentNumber", payment.getPaymentNumber());
        map.put("invoiceId", payment.getInvoice().getId());
        map.put("amount", payment.getAmount());
        map.put("method", payment.getMethod().name());
        map.put("status", payment.getStatus().name());
        map.put("transactionRef", payment.getTransactionRef());
        map.put("gateway", payment.getGateway());
        map.put("paidAt", payment.getPaidAt());
        return map;
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> items(Object value) {
        if (!(value instanceof List<?> list) || list.isEmpty()) {
            throw ApiException.badRequest("At least one invoice item is required");
        }
        return list.stream().map(item -> {
            if (!(item instanceof Map<?, ?> map)) {
                throw ApiException.badRequest("Invalid invoice item");
            }
            Map<String, Object> converted = new LinkedHashMap<>();
            map.forEach((key, itemValue) -> converted.put(key.toString(), itemValue));
            return converted;
        }).toList();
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
}
