package com.agrisync.controller;

import com.agrisync.dto.request.DomainRequests.CreateComplaintRequest;
import com.agrisync.dto.request.DomainRequests.ResolveComplaintRequest;
import com.agrisync.dto.response.ApiResponse;
import com.agrisync.dto.response.DomainResponses.ComplaintResponse;
import com.agrisync.security.CurrentUser;
import com.agrisync.service.ComplaintService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/complaints")
public class ComplaintController {
    private final ComplaintService complaintService;

    public ComplaintController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ComplaintResponse>> create(@Valid @RequestBody CreateComplaintRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Complaint submitted.", complaintService.create(CurrentUser.id(), req)));
    }

    @GetMapping("/mine")
    public ApiResponse<List<ComplaintResponse>> mine() {
        return ApiResponse.ok(complaintService.listMine(CurrentUser.id()));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<ComplaintResponse>> all() {
        return ApiResponse.ok(complaintService.listAll());
    }

    @PostMapping("/{id}/resolve")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<ComplaintResponse> resolve(@PathVariable Long id,
                                                  @Valid @RequestBody ResolveComplaintRequest req) {
        return ApiResponse.ok("Complaint resolved.", complaintService.resolve(id, CurrentUser.id(), req));
    }
}
