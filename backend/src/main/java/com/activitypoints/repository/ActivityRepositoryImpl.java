package com.activitypoints.repository;

import com.activitypoints.model.Activity;
import com.activitypoints.model.Student;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ActivityRepositoryImpl implements ActivityRepositoryCustom {
    
    @Autowired
    private MongoTemplate mongoTemplate;
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Override
    public List<Activity> findByStudentRegistrationNumber(String registrationNumber) {
        // First find the student by registration number
        Student student = studentRepository.findByRegistrationNumber(registrationNumber)
                .orElse(null);
        
        if (student == null) {
            return List.of(); // Return empty list if student not found
        }
        
        // Then find activities for that student using DBRef
        Query query = new Query(Criteria.where("student").is(student));
        return mongoTemplate.find(query, Activity.class);
    }
}

