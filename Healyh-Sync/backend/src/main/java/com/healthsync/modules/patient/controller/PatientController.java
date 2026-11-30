package com.healthsync.modules.patient.controller;

import com.healthsync.common.ApiResponse;
import com.healthsync.modules.patient.dto.PatientDocumentResponse;
import com.healthsync.modules.patient.dto.PatientRequest;
import com.healthsync.modules.patient.dto.PatientResponse;
import com.healthsync.modules.patient.service.PatientService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/patients")
@RequiredArgsConstructor
public class PatientController {

    private final PatientService patientService;

    @GetMapping
    public ApiResponse<List<PatientResponse>> list(@RequestParam(required = false) String term, Pageable pageable) {
        return ApiResponse.ok(patientService.list(term, pageable));
    }

    @GetMapping("/{id}")
    public ApiResponse<PatientResponse> get(@PathVariable UUID id) {
        return ApiResponse.ok(patientService.get(id));
    }

    @PostMapping
    public ApiResponse<PatientResponse> create(@Valid @RequestBody PatientRequest request) {
        return ApiResponse.created(patientService.create(request));
    }

    @PatchMapping("/{id}")
    public ApiResponse<PatientResponse> update(@PathVariable UUID id, @Valid @RequestBody PatientRequest request) {
        return ApiResponse.ok("Patient updated", patientService.update(id, request));
    }

    @PatchMapping("/{id}/deactivate")
    public ApiResponse<Void> deactivate(@PathVariable UUID id) {
        patientService.deactivate(id);
        return ApiResponse.ok("Patient deactivated", null);
    }

    @GetMapping("/{id}/documents")
    public ApiResponse<List<PatientDocumentResponse>> documents(@PathVariable UUID id) {
        return ApiResponse.ok(patientService.documents(id));
    }

    @PostMapping(value = "/{id}/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<PatientDocumentResponse> upload(@PathVariable UUID id,
                                                       @RequestParam("file") MultipartFile file,
                                                       @RequestParam(required = false) String category) {
        return ApiResponse.created(patientService.upload(id, file, category));
    }

    @GetMapping("/{id}/documents/{documentId}/download")
    public ResponseEntity<ByteArrayResource> download(@PathVariable UUID id, @PathVariable UUID documentId) {
        PatientService.DocumentDownload download = patientService.download(id, documentId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + download.fileName() + "\"")
                .contentType(MediaType.parseMediaType(download.contentType()))
                .body(new ByteArrayResource(download.bytes()));
    }
}
