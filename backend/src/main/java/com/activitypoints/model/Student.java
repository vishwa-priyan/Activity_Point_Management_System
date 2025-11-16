package com.activitypoints.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DBRef;

import java.util.ArrayList;
import java.util.List;

@Document(collection = "students")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Student {
    
    @Id
    private String id;
    
    @Indexed(unique = true)
    private String registrationNumber;
    
    private String name;
    
    @Indexed(unique = true)
    private String email;
    
    private String userId; // Reference to User collection
    
    private double totalPoints = 0.0;
    
    @DBRef(lazy = true)
    private List<Activity> activities = new ArrayList<>();
}

