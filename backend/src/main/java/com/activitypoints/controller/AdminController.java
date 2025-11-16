package com.activitypoints.controller;

import com.activitypoints.dto.ActivityResponse;
import com.activitypoints.dto.ApprovalRequest;
import com.activitypoints.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {
    
    @Autowired
    private AdminService adminService;
    
    @GetMapping("/activities")
    public ResponseEntity<List<ActivityResponse>> getAllActivities(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String studentReg,
            @RequestParam(required = false) String activityType) {
        List<ActivityResponse> activities = adminService.getAllActivities(status, studentReg, activityType);
        return ResponseEntity.ok(activities);
    }
    
    @PostMapping("/activities/{id}/approve")
    public ResponseEntity<ActivityResponse> approveActivity(
            @PathVariable String id,
            @Valid @RequestBody ApprovalRequest request) {
        ActivityResponse activity = adminService.approveActivity(id, request);
        return ResponseEntity.ok(activity);
    }
    
    @PostMapping("/activities/{id}/reject")
    public ResponseEntity<ActivityResponse> rejectActivity(
            @PathVariable String id,
            @Valid @RequestBody ApprovalRequest request) {
        ActivityResponse activity = adminService.rejectActivity(id, request);
        return ResponseEntity.ok(activity);
    }
    
    @PutMapping("/activities/{id}/credit-points")
    public ResponseEntity<ActivityResponse> updateCreditPoints(
            @PathVariable String id,
            @RequestBody ApprovalRequest request) {
        ActivityResponse activity = adminService.updateCreditPoints(id, request.getCreditPoints());
        return ResponseEntity.ok(activity);
    }
}

