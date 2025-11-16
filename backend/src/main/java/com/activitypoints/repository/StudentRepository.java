package com.activitypoints.repository;

import com.activitypoints.model.Student;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StudentRepository extends MongoRepository<Student, String> {
    Optional<Student> findByRegistrationNumber(String registrationNumber);
    Optional<Student> findByEmail(String email);
    Optional<Student> findByUserId(String userId);
    boolean existsByRegistrationNumber(String registrationNumber);
}

