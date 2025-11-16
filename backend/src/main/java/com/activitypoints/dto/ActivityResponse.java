package com.activitypoints.dto;

import com.activitypoints.model.Activity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ActivityResponse {
    private String id;
    private String studentName;
    private String studentRegNumber;
    private String activityType;
    private String eventName;
    private String organizingBody;
    private LocalDate eventDate;
    private String description;
    private String certificateUrl;
    private Double creditPoints;
    private Activity.ActivityStatus status;
    private String rejectionReason;
}

