package com.activitypoints.util;

import com.activitypoints.model.Student;
import com.activitypoints.model.User;
import com.activitypoints.repository.StudentRepository;
import com.activitypoints.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Override
    public void run(String... args) throws Exception {
        // Create admin user if not exists
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole("ADMIN");
            admin.setEmail("admin@university.edu");
            admin.setEnabled(true);
            userRepository.save(admin);
            System.out.println("Admin user created: admin/admin123");
        }
        
        // Create sample student if not exists
        if (!userRepository.existsByUsername("STU001")) {
            User studentUser = new User();
            studentUser.setUsername("STU001");
            studentUser.setPassword(passwordEncoder.encode("student123"));
            studentUser.setRole("STUDENT");
            studentUser.setEmail("student1@university.edu");
            studentUser.setEnabled(true);
            studentUser = userRepository.save(studentUser);
            
            Student student = new Student();
            student.setRegistrationNumber("STU001");
            student.setName("John Doe");
            student.setEmail("student1@university.edu");
            student.setUserId(studentUser.getId());
            student.setTotalPoints(0.0);
            studentRepository.save(student);
            System.out.println("Sample student created: STU001/student123");
        }
    }
}

