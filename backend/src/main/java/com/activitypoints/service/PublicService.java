package com.activitypoints.service;

import com.activitypoints.dto.ActivityResponse;
import com.activitypoints.model.Activity;
import com.activitypoints.model.Student;
import com.activitypoints.repository.ActivityRepository;
import com.activitypoints.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PublicService {
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private ActivityRepository activityRepository;
    
    public Map<String, Object> getPublicStudentData(String registrationNumber) {
        Student student = studentRepository.findByRegistrationNumber(registrationNumber)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        
        List<Activity> activities = activityRepository.findByStudent(student);
        List<ActivityResponse> approvedActivities = activities.stream()
                .filter(a -> a.getStatus() == Activity.ActivityStatus.APPROVED)
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        
        Map<String, Object> response = new HashMap<>();
        response.put("name", student.getName());
        response.put("registrationNumber", student.getRegistrationNumber());
        response.put("totalPoints", student.getTotalPoints());
        response.put("activities", approvedActivities);
        
        return response;
    }
    
    private ActivityResponse convertToResponse(Activity activity) {
        ActivityResponse response = new ActivityResponse();
        response.setId(activity.getId());
        response.setStudentName(activity.getStudent().getName());
        response.setStudentRegNumber(activity.getStudent().getRegistrationNumber());
        response.setActivityType(activity.getActivityType());
        response.setEventName(activity.getEventName());
        response.setOrganizingBody(activity.getOrganizingBody());
        response.setEventDate(activity.getEventDate());
        response.setDescription(activity.getDescription());
        response.setCertificateUrl(null); // Don't expose certificate URLs in public view
        response.setCreditPoints(activity.getCreditPoints());
        response.setStatus(activity.getStatus());
        response.setRejectionReason(null); // Don't expose rejection reasons in public view
        return response;
    }
}

