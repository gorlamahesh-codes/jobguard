package com.jobguard.controller;

import com.jobguard.dto.request.Requests.CandidateProfileUpdate;
import com.jobguard.dto.response.Responses.CandidateDashboard;
import com.jobguard.dto.response.Responses.CandidateProfileResponse;
import com.jobguard.service.CandidateService;
import com.jobguard.service.FileDownload;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/candidate")
public class CandidateController {
    private final CandidateService service;

    public CandidateController(CandidateService service) { this.service = service; }

    @GetMapping("/dashboard")
    public CandidateDashboard dashboard() { return service.dashboard(); }

    @GetMapping("/profile")
    public CandidateProfileResponse profile() { return service.getProfile(); }

    @PutMapping("/profile")
    public CandidateProfileResponse update(@Valid @RequestBody CandidateProfileUpdate r) { return service.updateProfile(r); }

    @PostMapping(value = "/resume", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public CandidateProfileResponse uploadResume(@RequestParam("file") MultipartFile file) { return service.uploadResume(file); }

    @GetMapping("/resume")
    public ResponseEntity<org.springframework.core.io.Resource> downloadResume() {
        return toResponse(service.resume());
    }

    static ResponseEntity<org.springframework.core.io.Resource> toResponse(FileDownload f) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(f.filename(), StandardCharsets.UTF_8).build().toString())
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(f.resource());
    }
}
