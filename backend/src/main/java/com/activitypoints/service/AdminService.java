package com.activitypoints.service;

import com.activitypoints.dto.ActivityResponse;
import com.activitypoints.dto.ApprovalRequest;
import com.activitypoints.model.Activity;
import com.activitypoints.model.Student;
import com.activitypoints.repository.ActivityRepository;
import com.activitypoints.repository.ActivityRepositoryCustom;
import com.activitypoints.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AdminService {
    
    @Autowired
    private ActivityRepository activityRepository;
    
    @Autowired
    private StudentRepository studentRepository;
    
    public List<ActivityResponse> getAllActivities(String status, String studentReg, String activityType) {
        try {
            List<Activity> activities;
            
            // Normalize filter values
            boolean hasStatus = status != null && !status.trim().isEmpty();
            boolean hasStudentReg = studentReg != null && !studentReg.trim().isEmpty();
            boolean hasActivityType = activityType != null && !activityType.trim().isEmpty();
            
            String normalizedStudentReg = hasStudentReg ? studentReg.trim() : "";
            String normalizedActivityType = hasActivityType ? activityType.trim() : "";
            
            if (hasStatus) {
                try {
                    Activity.ActivityStatus activityStatus = Activity.ActivityStatus.valueOf(status.trim().toUpperCase());
                    
                    // Apply filters based on what's provided
                    if (hasStudentReg && hasActivityType) {
                        // Filter by status, student registration, and activity type
                        List<Activity> allByStatus = activityRepository.findByStatusOnly(activityStatus);
                        List<Activity> byStudentReg = ((ActivityRepositoryCustom) activityRepository).findByStudentRegistrationNumber(normalizedStudentReg);
                        List<Activity> byActivityType = activityRepository.findByActivityType(normalizedActivityType);
                        // Find intersection of all three
                        Set<String> studentRegIds = byStudentReg.stream()
                                .map(Activity::getId)
                                .collect(Collectors.toSet());
                        Set<String> activityTypeIds = byActivityType.stream()
                                .map(Activity::getId)
                                .collect(Collectors.toSet());
                        activities = allByStatus.stream()
                                .filter(a -> studentRegIds.contains(a.getId()) && activityTypeIds.contains(a.getId()))
                                .collect(Collectors.toList());
                    } else if (hasStudentReg) {
                        // Filter by status and student registration
                        List<Activity> allByStatus = activityRepository.findByStatusOnly(activityStatus);
                        List<Activity> byStudentReg = ((ActivityRepositoryCustom) activityRepository).findByStudentRegistrationNumber(normalizedStudentReg);
                        // Find intersection
                        Set<String> studentRegIds = byStudentReg.stream()
                                .map(Activity::getId)
                                .collect(Collectors.toSet());
                        activities = allByStatus.stream()
                                .filter(a -> studentRegIds.contains(a.getId()))
                                .collect(Collectors.toList());
                    } else if (hasActivityType) {
                        activities = activityRepository.findByStatusAndActivityType(activityStatus, normalizedActivityType);
                    } else {
                        activities = activityRepository.findByStatusOnly(activityStatus);
                    }
                } catch (IllegalArgumentException e) {
                    // Invalid status, return all activities
                    activities = activityRepository.findAll();
                }
            } else {
                // No status filter
                if (hasStudentReg && hasActivityType) {
                    // Filter by student registration and activity type
                    List<Activity> byStudentReg = ((ActivityRepositoryCustom) activityRepository).findByStudentRegistrationNumber(normalizedStudentReg);
                    List<Activity> byActivityType = activityRepository.findByActivityType(normalizedActivityType);
                    // Find intersection
                    Set<String> activityTypeIds = byActivityType.stream()
                            .map(Activity::getId)
                            .collect(Collectors.toSet());
                    activities = byStudentReg.stream()
                            .filter(a -> activityTypeIds.contains(a.getId()))
                            .collect(Collectors.toList());
                } else if (hasStudentReg) {
                    activities = ((ActivityRepositoryCustom) activityRepository).findByStudentRegistrationNumber(normalizedStudentReg);
                } else if (hasActivityType) {
                    activities = activityRepository.findByActivityType(normalizedActivityType);
                } else {
                    // No filters at all, return all activities
                    activities = activityRepository.findAll();
                }
            }
            
            if (activities == null) {
                activities = new ArrayList<>();
            }
            
            return activities.stream()
                    .map(this::convertToResponse)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    @Transactional
    public ActivityResponse approveActivity(String activityId, ApprovalRequest request) {
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new RuntimeException("Activity not found"));
        
        activity.setStatus(Activity.ActivityStatus.APPROVED);
        activity.setCreditPoints(request.getCreditPoints());
        activity.setRejectionReason(null);
        
        activity = activityRepository.save(activity);
        
        // Update student total points
        updateStudentTotalPoints(activity.getStudent());
        
        return convertToResponse(activity);
    }
    
    @Transactional
    public ActivityResponse rejectActivity(String activityId, ApprovalRequest request) {
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new RuntimeException("Activity not found"));
        
        activity.setStatus(Activity.ActivityStatus.REJECTED);
        activity.setRejectionReason(request.getRejectionReason());
        
        activity = activityRepository.save(activity);
        
        return convertToResponse(activity);
    }
    
    @Transactional
    public ActivityResponse updateCreditPoints(String activityId, Double creditPoints) {
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new RuntimeException("Activity not found"));
        
        if (activity.getStatus() != Activity.ActivityStatus.APPROVED) {
            throw new RuntimeException("Can only update credit points for approved activities");
        }
        
        activity.setCreditPoints(creditPoints);
        activity = activityRepository.save(activity);
        
        // Update student total points
        updateStudentTotalPoints(activity.getStudent());
        
        return convertToResponse(activity);
    }
    
    private void updateStudentTotalPoints(Student student) {
        List<Activity> approvedActivities = activityRepository.findByStudent(student).stream()
                .filter(a -> a.getStatus() == Activity.ActivityStatus.APPROVED)
                .toList();
        
        double totalPoints = approvedActivities.stream()
                .mapToDouble(Activity::getCreditPoints)
                .sum();
        
        student.setTotalPoints(totalPoints);
        studentRepository.save(student);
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
        response.setCertificateUrl(activity.getCertificateUrl());
        response.setCreditPoints(activity.getCreditPoints());
        response.setStatus(activity.getStatus());
        response.setRejectionReason(activity.getRejectionReason());
        return response;
    }
}

