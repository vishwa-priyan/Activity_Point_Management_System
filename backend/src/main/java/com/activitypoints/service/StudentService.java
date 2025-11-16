package com.activitypoints.service;

import com.activitypoints.dto.ActivityRequest;
import com.activitypoints.dto.ActivityResponse;
import com.activitypoints.dto.StudentProfileResponse;
import com.activitypoints.model.Activity;
import com.activitypoints.model.Student;
import com.activitypoints.repository.ActivityRepository;
import com.activitypoints.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class StudentService {
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private ActivityRepository activityRepository;
    
    @Autowired
    private FileStorageService fileStorageService;
    
    public StudentProfileResponse getStudentProfile(String userId) {
        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        
        return new StudentProfileResponse(
            student.getId(),
            student.getName(),
            student.getRegistrationNumber(),
            student.getEmail(),
            student.getTotalPoints()
        );
    }
    
    public List<ActivityResponse> getStudentActivities(String userId) {
        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        
        List<Activity> activities = activityRepository.findByStudent(student);
        return activities.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public ActivityResponse createActivity(String userId, ActivityRequest request) {
        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        
        Activity activity = new Activity();
        activity.setStudent(student);
        activity.setActivityType(request.getActivityType());
        activity.setEventName(request.getEventName());
        activity.setOrganizingBody(request.getOrganizingBody());
        activity.setEventDate(request.getEventDate());
        activity.setDescription(request.getDescription());
        activity.setStatus(Activity.ActivityStatus.PENDING);
        
        // Set default credit points if not provided
        if (request.getCreditPoints() != null) {
            activity.setCreditPoints(request.getCreditPoints());
        } else {
            activity.setCreditPoints(getDefaultCreditPoints(request.getActivityType()));
        }
        
        // Handle certificate upload
        if (request.getCertificate() != null && !request.getCertificate().isEmpty()) {
            try {
                String certificateUrl = fileStorageService.storeFile(request.getCertificate());
                activity.setCertificateUrl(certificateUrl);
            } catch (Exception e) {
                throw new RuntimeException("Failed to upload certificate: " + e.getMessage());
            }
        }
        
        activity = activityRepository.save(activity);
        return convertToResponse(activity);
    }
    
    @Transactional
    public ActivityResponse updateActivity(String userId, String activityId, ActivityRequest request) {
        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        
        Activity activity = activityRepository.findByIdAndStudent(activityId, student)
                .orElseThrow(() -> new RuntimeException("Activity not found"));
        
        if (activity.getStatus() != Activity.ActivityStatus.PENDING) {
            throw new RuntimeException("Only pending activities can be updated");
        }
        
        activity.setActivityType(request.getActivityType());
        activity.setEventName(request.getEventName());
        activity.setOrganizingBody(request.getOrganizingBody());
        activity.setEventDate(request.getEventDate());
        activity.setDescription(request.getDescription());
        
        if (request.getCreditPoints() != null) {
            activity.setCreditPoints(request.getCreditPoints());
        }
        
        // Handle certificate upload
        if (request.getCertificate() != null && !request.getCertificate().isEmpty()) {
            try {
                // Delete old certificate if exists
                if (activity.getCertificateUrl() != null) {
                    fileStorageService.deleteFile(activity.getCertificateUrl());
                }
                String certificateUrl = fileStorageService.storeFile(request.getCertificate());
                activity.setCertificateUrl(certificateUrl);
            } catch (Exception e) {
                throw new RuntimeException("Failed to upload certificate: " + e.getMessage());
            }
        }
        
        activity = activityRepository.save(activity);
        return convertToResponse(activity);
    }
    
    @Transactional
    public void deleteActivity(String userId, String activityId) {
        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        
        Activity activity = activityRepository.findByIdAndStudent(activityId, student)
                .orElseThrow(() -> new RuntimeException("Activity not found"));
        
        if (activity.getStatus() != Activity.ActivityStatus.PENDING) {
            throw new RuntimeException("Only pending activities can be deleted");
        }
        
        // Delete certificate if exists
        if (activity.getCertificateUrl() != null) {
            fileStorageService.deleteFile(activity.getCertificateUrl());
        }
        
        activityRepository.delete(activity);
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
    
    private double getDefaultCreditPoints(String activityType) {
        return switch (activityType) {
            case "Technical Talk" -> 5.0;
            case "Paper Presenter" -> 10.0;
            case "Non-Technical Participant" -> 2.0;
            case "Student Volunteer" -> 3.0;
            case "Technical Participant" -> 4.0;
            case "Student Council Member" -> 5.0;
            case "Office Bearer" -> 8.0;
            case "Class Representative" -> 4.0;
            case "Club Member" -> 3.0;
            case "Organizer" -> 6.0;
            case "Coordinator" -> 5.0;
            case "First Place" -> 15.0;
            case "Second Place" -> 10.0;
            case "Third Place" -> 5.0;
            default -> 0.0;
        };
    }
}

