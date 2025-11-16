package com.activitypoints.repository;

import com.activitypoints.model.Activity;
import com.activitypoints.model.Student;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ActivityRepository extends MongoRepository<Activity, String>, ActivityRepositoryCustom {
    List<Activity> findByStudent(Student student);
    List<Activity> findByStatus(Activity.ActivityStatus status);
    
    @Query("{ 'status': ?0 }")
    List<Activity> findByStatusOnly(Activity.ActivityStatus status);
    
    @Query("{ 'status': ?0, 'student.registrationNumber': { $regex: ?1, $options: 'i' } }")
    List<Activity> findByStatusAndStudentReg(Activity.ActivityStatus status, String studentReg);
    
    @Query("{ 'status': ?0, 'activityType': { $regex: ?2, $options: 'i' } }")
    List<Activity> findByStatusAndActivityType(Activity.ActivityStatus status, String activityType);
    
    @Query("{ 'status': ?0, 'student.registrationNumber': { $regex: ?1, $options: 'i' }, 'activityType': { $regex: ?2, $options: 'i' } }")
    List<Activity> findByFilters(Activity.ActivityStatus status, String studentReg, String activityType);
    
    // Note: findByStudentReg is now implemented in ActivityRepositoryImpl
    // to properly handle DBRef queries
    
    @Query("{ 'activityType': { $regex: ?0, $options: 'i' } }")
    List<Activity> findByActivityType(String activityType);
    
    @Query("{ 'student.registrationNumber': { $regex: ?0, $options: 'i' }, 'activityType': { $regex: ?1, $options: 'i' } }")
    List<Activity> findByStudentRegAndActivityType(String studentReg, String activityType);
    
    Optional<Activity> findByIdAndStudent(String id, Student student);
}

