package com.activitypoints.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DBRef;

import java.time.LocalDate;

@Document(collection = "activities")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Activity {
    
    @Id
    private String id;
    
    @DBRef
    private Student student;
    
    private String activityType; // Technical Talk, Paper Presenter, etc.
    
    private String eventName;
    
    private String organizingBody;
    
    private LocalDate eventDate;
    
    private String description;
    
    private String certificateUrl; // Path to uploaded certificate
    
    private double creditPoints = 0.0;
    
    private ActivityStatus status = ActivityStatus.PENDING;
    
    private String rejectionReason;
    
    public enum ActivityStatus {
        PENDING,
        APPROVED,
        REJECTED
    }
}

