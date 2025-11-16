package com.activitypoints.controller;

import com.activitypoints.service.PublicService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/public")
@CrossOrigin(origins = "*")
public class PublicController {
    
    @Autowired
    private PublicService publicService;
    
    @GetMapping("/student/{regNumber}")
    public ResponseEntity<Map<String, Object>> getStudentData(@PathVariable String regNumber) {
        try {
            Map<String, Object> data = publicService.getPublicStudentData(regNumber);
            return ResponseEntity.ok(data);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}

