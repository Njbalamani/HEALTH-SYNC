package com.healthsync.modules.billing.service;

import com.healthsync.common.ApiException;
import com.healthsync.common.NumberGenerator;
import com.healthsync.modules.audit.service.Auditable;
import com.healthsync.modules.billing.entity.InsuranceClaim;
import com.healthsync.modules.billing.entity.InsurancePolicy;
import com.healthsync.modules.billing.repository.InvoiceRepository;
import com.healthsync.modules.billing.repository.InsuranceClaimRepository;
import com.healthsync.modules.billing.repository.InsurancePolicyRepository;
import com.healthsync.modules.identity.entity.Role;
import com.healthsync.modules.patient.repository.PatientRepository;
import com.healthsync.security.SecurityUtils;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InsuranceService {

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd").withZone(ZoneOffset.UTC);

    private final InsurancePolicyRepository policyRepository;
    private final InsuranceClaimRepository claimRepository;
    private final PatientRepository patientRepository;
    private final InvoiceRepository invoiceRepository;
    private final SecurityUtils securityUtils;

    @Transactional(readOnly = true)
    public List<Map<String, Object>> policies(UUID patientId) {
        List<InsurancePolicy> policies = patientId == null
                ? policyRepository.findAll()
                : policyRepository.findByPatientId(requireAccessiblePatient(patientId));
        return policies.stream().map(this::toMap).toList();
    }

    @Auditable(action = "INSURANCE_POLICY_CREATE", entityType = "INSURANCE_POLICY")
    @Transactional
    public Map<String, Object> createPolicy(Map<String, Object> body) {
        securityUtils.requireAnyRole(Role.BILLING_OFFICER, Role.SUPER_ADMIN, Role.HOSPITAL_ADMIN);
        UUID patientId = resolvePatientId(body);
        securityUtils.requirePatientAccess(patientId);
        InsurancePolicy policy = new InsurancePolicy();
        policy.setPolicyNumber(resolvePolicyNumber(body));
        policy.setPatient(patientRepository.findById(patientId)
                .orElseThrow(() -> ApiException.notFound("Patient not found")));
        Object provider = body.get("providerName");
        if (provider == null) {
            provider = body.get("provider");
        }
        policy.setProviderName(requiredValue(provider, "providerName"));
        Object plan = body.get("planName");
        if (plan == null) {
            plan = body.get("plan");
        }
        policy.setPlanName(plan == null ? null : plan.toString());
        policy.setGroupNumber((String) body.get("groupNumber"));
        Object coverage = body.get("coverageAmount");
        if (coverage == null) {
            coverage = body.get("coverage");
        }
        policy.setCoverageAmount(coverageValue(coverage));
        Object startDate = body.get("startDate");
        if (startDate != null) {
            policy.setStartDate(LocalDate.parse(startDate.toString()));
        }
        Object endDate = body.get("endDate");
        if (endDate == null) {
            endDate = body.get("validUntil");
        }
        if (endDate != null) {
            policy.setEndDate(LocalDate.parse(endDate.toString()));
        }
        Object status = body.get("status");
        if (status != null) {
            policy.setActive(activeValue(status));
        }
        return toMap(policyRepository.save(policy));
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> claims(UUID patientId) {
        List<InsuranceClaim> claims = patientId == null
                ? claimRepository.findAll()
                : claimRepository.findByPolicyPatientIdOrderByCreatedAtDesc(requireAccessiblePatient(patientId));
        return claims.stream().map(this::toMap).toList();
    }

    @Auditable(action = "INSURANCE_CLAIM_CREATE", entityType = "INSURANCE_CLAIM")
    @Transactional
    public Map<String, Object> createClaim(Map<String, Object> body) {
        securityUtils.requireAnyRole(Role.BILLING_OFFICER, Role.SUPER_ADMIN, Role.HOSPITAL_ADMIN);
        UUID patientId = body.get("policyId") == null && body.get("invoiceId") == null
                ? resolvePatientId(body)
                : null;
        InsuranceClaim claim = new InsuranceClaim();
        claim.setClaimNumber(resolveClaimNumber(body));
        claim.setPolicy(policyRepository.findById(resolvePolicyId(body, patientId))
                .orElseThrow(() -> ApiException.notFound("Insurance policy not found")));
        claim.setInvoice(invoiceRepository.findById(resolveInvoiceId(body, patientId))
                .orElseThrow(() -> ApiException.notFound("Invoice not found")));
        Object amount = body.get("claimAmount");
        if (amount == null) {
            amount = body.get("amount");
        }
        if (amount == null) {
            throw ApiException.badRequest("claimAmount is required");
        }
        claim.setClaimAmount(decimalValue(amount, "claimAmount"));
        Object status = body.get("status");
        claim.setStatus(status == null ? InsuranceClaim.Status.DRAFT : claimStatusValue(status));
        Object submittedAt = body.get("submittedAt");
        if (submittedAt != null) {
            claim.setSubmittedAt(instantValue(submittedAt));
        } else if (claim.getStatus() == InsuranceClaim.Status.SUBMITTED) {
            claim.setSubmittedAt(Instant.now());
        }
        return toMap(claimRepository.save(claim));
    }

    @Transactional
    public Map<String, Object> updateClaim(UUID id, String status, String approvedAmount, String rejectionReason) {
        securityUtils.requireAnyRole(Role.BILLING_OFFICER, Role.SUPER_ADMIN, Role.HOSPITAL_ADMIN);
        InsuranceClaim claim = claimRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Insurance claim not found"));
        claim.setStatus(claimStatusValue(status));
        if (approvedAmount != null) {
            claim.setApprovedAmount(new BigDecimal(approvedAmount));
        }
        claim.setRejectionReason(rejectionReason);
        if (claim.getStatus() == InsuranceClaim.Status.SUBMITTED) {
            claim.setSubmittedAt(Instant.now());
        }
        if (claim.getStatus() == InsuranceClaim.Status.APPROVED
                || claim.getStatus() == InsuranceClaim.Status.REJECTED
                || claim.getStatus() == InsuranceClaim.Status.PAID) {
            claim.setResolvedAt(Instant.now());
        }
        return toMap(claimRepository.save(claim));
    }

    private UUID requireAccessiblePatient(UUID patientId) {
        securityUtils.requirePatientAccess(patientId);
        return patientId;
    }

    private Map<String, Object> toMap(InsurancePolicy policy) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", policy.getId());
        map.put("policyNumber", policy.getPolicyNumber());
        map.put("patientId", policy.getPatient().getId());
        map.put("patientName", fullName(policy.getPatient().getFirstName(), policy.getPatient().getLastName()));
        map.put("providerName", policy.getProviderName());
        map.put("provider", providerLabel(policy.getProviderName()));
        map.put("planName", policy.getPlanName());
        map.put("plan", policy.getPlanName());
        map.put("groupNumber", policy.getGroupNumber());
        map.put("coverageAmount", policy.getCoverageAmount());
        map.put("coverage", coverageLabel(policy.getCoverageAmount()));
        map.put("startDate", policy.getStartDate());
        map.put("endDate", policy.getEndDate());
        map.put("validUntil", policy.getEndDate() == null ? null : policy.getEndDate().toString());
        map.put("active", policy.isActive());
        String status = policyStatusLabel(policy);
        map.put("status", status);
        map.put("statusDisplay", status);
        return map;
    }

    private Map<String, Object> toMap(InsuranceClaim claim) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", claim.getId());
        map.put("claimNumber", claim.getClaimNumber());
        map.put("policyId", claim.getPolicy().getId());
        map.put("invoiceId", claim.getInvoice().getId());
        map.put("patientName", fullName(claim.getPolicy().getPatient().getFirstName(),
                claim.getPolicy().getPatient().getLastName()));
        map.put("provider", providerLabel(claim.getPolicy().getProviderName()));
        map.put("claimAmount", claim.getClaimAmount());
        map.put("amount", claim.getClaimAmount());
        map.put("approvedAmount", claim.getApprovedAmount());
        String status = claimStatusLabel(claim.getStatus());
        map.put("status", status);
        map.put("statusDisplay", status);
        map.put("statusCode", claim.getStatus() == null ? null : claim.getStatus().name());
        map.put("submittedAt", claim.getSubmittedAt());
        map.put("submittedAtDisplay", dateLabel(claim.getSubmittedAt()));
        map.put("resolvedAt", claim.getResolvedAt());
        map.put("rejectionReason", claim.getRejectionReason());
        return map;
    }

    private String policyStatusLabel(InsurancePolicy policy) {
        if (!policy.isActive()
                || policy.getEndDate() != null && policy.getEndDate().isBefore(LocalDate.now())) {
            return "Expired";
        }
        if (policy.getStartDate() != null && policy.getStartDate().isAfter(LocalDate.now())) {
            return "Pending";
        }
        return "Active";
    }

    private String providerLabel(String provider) {
        if (provider == null || provider.isBlank()) {
            return null;
        }
        return switch (provider.trim().toUpperCase()) {
            case "BLUECROSS HEALTH", "BLUE CROSS HEALTH" -> "BlueCross Health";
            case "MERIDIAN CARE" -> "Meridian Care";
            case "NORTHSTAR HEALTH" -> "Northstar Health";
            default -> provider;
        };
    }

    private String coverageLabel(BigDecimal coverage) {
        if (coverage == null) {
            return null;
        }
        BigDecimal value = coverage;
        if (value.compareTo(BigDecimal.ONE) <= 0) {
            value = value.multiply(BigDecimal.valueOf(100));
        }
        return value.stripTrailingZeros().toPlainString() + "%";
    }

    private BigDecimal coverageValue(Object value) {
        if (value == null) {
            return null;
        }
        String text = value.toString().replace("%", "").replace(",", "").trim();
        if (text.isEmpty()) {
            return null;
        }
        try {
            return new BigDecimal(text);
        } catch (NumberFormatException exception) {
            throw ApiException.badRequest("Invalid coverage");
        }
    }

    private boolean activeValue(Object value) {
        String label = value.toString().trim();
        try {
            return !(switch (label.toUpperCase()) {
                case "EXPIRED" -> false;
                case "ACTIVE", "PENDING" -> true;
                default -> throw new IllegalArgumentException();
            });
        } catch (IllegalArgumentException exception) {
            throw ApiException.badRequest("Invalid status");
        }
    }

    private String claimStatusLabel(InsuranceClaim.Status status) {
        if (status == null) {
            return null;
        }
        return switch (status) {
            case DRAFT -> "Draft";
            case SUBMITTED, IN_REVIEW, PARTIALLY_APPROVED -> "Under Review";
            case APPROVED -> "Approved";
            case PAID -> "Paid";
            case REJECTED -> "Rejected";
        };
    }

    private InsuranceClaim.Status claimStatusValue(Object value) {
        String label = value.toString().trim();
        try {
            return InsuranceClaim.Status.valueOf(label.toUpperCase());
        } catch (IllegalArgumentException ignored) {
            return switch (label.toLowerCase()) {
                case "draft" -> InsuranceClaim.Status.DRAFT;
                case "submitted" -> InsuranceClaim.Status.SUBMITTED;
                case "under review" -> InsuranceClaim.Status.IN_REVIEW;
                case "approved" -> InsuranceClaim.Status.APPROVED;
                case "paid" -> InsuranceClaim.Status.PAID;
                case "rejected" -> InsuranceClaim.Status.REJECTED;
                default -> throw ApiException.badRequest("Invalid status");
            };
        }
    }

    private Instant instantValue(Object value) {
        String label = value.toString().trim();
        try {
            return Instant.parse(label);
        } catch (IllegalArgumentException ignored) {
            try {
                return LocalDate.parse(label).atStartOfDay(ZoneOffset.UTC).toInstant();
            } catch (IllegalArgumentException exception) {
                throw ApiException.badRequest("Invalid date");
            }
        }
    }

    private String dateLabel(Instant value) {
        return value == null ? null : DATE_FORMATTER.format(value);
    }

    private String fullName(String firstName, String lastName) {
        String first = firstName == null ? "" : firstName.trim();
        String last = lastName == null ? "" : lastName.trim();
        if (first.isEmpty()) {
            return last.isEmpty() ? null : last;
        }
        return last.isEmpty() ? first : first + " " + last;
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

    private String resolvePolicyNumber(Map<String, Object> body) {
        Object policyNumber = body.get("policyNumber");
        if (policyNumber != null && !policyNumber.toString().isBlank()) {
            String number = policyNumber.toString().trim();
            if (policyRepository.existsByPolicyNumber(number)) {
                throw ApiException.conflict("Policy number already exists");
            }
            return number;
        }
        String number;
        do {
            number = NumberGenerator.generate("POL");
        } while (policyRepository.existsByPolicyNumber(number));
        return number;
    }

    private String resolveClaimNumber(Map<String, Object> body) {
        Object claimNumber = body.get("claimNumber");
        if (claimNumber != null && !claimNumber.toString().isBlank()) {
            String number = claimNumber.toString().trim();
            if (claimRepository.existsByClaimNumber(number)) {
                throw ApiException.conflict("Claim number already exists");
            }
            return number;
        }
        String number;
        do {
            number = NumberGenerator.generate("CLM");
        } while (claimRepository.existsByClaimNumber(number));
        return number;
    }

    private UUID resolvePolicyId(Map<String, Object> body, UUID patientId) {
        Object policyId = body.get("policyId");
        if (policyId != null) {
            return uuid(policyId);
        }
        if (patientId == null) {
            throw ApiException.badRequest("Identifier is required");
        }
        Object provider = body.get("provider");
        String providerName = provider == null ? null : provider.toString().trim();
        var matches = policyRepository.findByPatientId(patientId).stream()
                .filter(policy -> providerName == null || providerName.isEmpty()
                        || providerName.equalsIgnoreCase(policy.getProviderName())
                        || providerName.equalsIgnoreCase(providerLabel(policy.getProviderName())))
                .sorted(Comparator.comparing(policy -> policy.getId().toString()))
                .toList();
        if (matches.isEmpty()) {
            throw ApiException.notFound("Insurance policy not found");
        }
        return matches.get(0).getId();
    }

    private UUID resolveInvoiceId(Map<String, Object> body, UUID patientId) {
        Object invoiceId = body.get("invoiceId");
        if (invoiceId != null) {
            return uuid(invoiceId);
        }
        if (patientId == null) {
            throw ApiException.badRequest("Identifier is required");
        }
        var invoices = invoiceRepository.findByPatientIdOrderByIssueDateDesc(patientId);
        Object amount = body.get("amount");
        if (amount == null) {
            amount = body.get("claimAmount");
        }
        BigDecimal target = amount == null ? null : decimalValue(amount, "amount");
        if (target != null && target.signum() != 0) {
            invoices = invoices.stream()
                    .filter(invoice -> invoice.getTotalAmount() != null
                            && invoice.getTotalAmount().compareTo(target) == 0)
                    .toList();
        }
        if (invoices.isEmpty()) {
            throw ApiException.notFound("Invoice not found");
        }
        return invoices.get(0).getId();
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

    private String requiredValue(Object value, String key) {
        if (value == null || value.toString().isBlank()) {
            throw ApiException.badRequest(key + " is required");
        }
        return value.toString();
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
