package com.activitypoints.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ActivityRequest {
    
    @NotBlank(message = "Activity type is required")
    private String activityType;
    
    @NotBlank(message = "Event name is required")
    private String eventName;
    
    @NotBlank(message = "Organizing body is required")
    private String organizingBody;
    
    @NotNull(message = "Event date is required")
    private LocalDate eventDate;
    
    private String description;
    
    private MultipartFile certificate;
    
    private Double creditPoints;
}

