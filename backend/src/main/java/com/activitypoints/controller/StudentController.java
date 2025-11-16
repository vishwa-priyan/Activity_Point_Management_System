package com.activitypoints.controller;

import com.activitypoints.dto.ActivityRequest;
import com.activitypoints.dto.ActivityResponse;
import com.activitypoints.dto.StudentProfileResponse;
import com.activitypoints.model.User;
import com.activitypoints.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/student")
@CrossOrigin(origins = "*")
public class StudentController {
    
    @Autowired
    private StudentService studentService;
    
    @GetMapping("/profile")
    public ResponseEntity<StudentProfileResponse> getProfile(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        StudentProfileResponse profile = studentService.getStudentProfile(user.getId());
        return ResponseEntity.ok(profile);
    }
    
    @GetMapping("/activities")
    public ResponseEntity<List<ActivityResponse>> getActivities(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        List<ActivityResponse> activities = studentService.getStudentActivities(user.getId());
        return ResponseEntity.ok(activities);
    }
    
    @PostMapping("/activities")
    public ResponseEntity<ActivityResponse> createActivity(
            Authentication authentication,
            @Valid @ModelAttribute ActivityRequest request) {
        User user = (User) authentication.getPrincipal();
        ActivityResponse activity = studentService.createActivity(user.getId(), request);
        return ResponseEntity.ok(activity);
    }
    
    @PutMapping("/activities/{id}")
    public ResponseEntity<ActivityResponse> updateActivity(
            Authentication authentication,
            @PathVariable String id,
            @Valid @ModelAttribute ActivityRequest request) {
        User user = (User) authentication.getPrincipal();
        ActivityResponse activity = studentService.updateActivity(user.getId(), id, request);
        return ResponseEntity.ok(activity);
    }
    
    @DeleteMapping("/activities/{id}")
    public ResponseEntity<Void> deleteActivity(
            Authentication authentication,
            @PathVariable String id) {
        User user = (User) authentication.getPrincipal();
        studentService.deleteActivity(user.getId(), id);
        return ResponseEntity.ok().build();
    }
}

