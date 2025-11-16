package com.activitypoints.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentProfileResponse {
    private String id;
    private String name;
    private String registrationNumber;
    private String email;
    private Double totalPoints;
}

