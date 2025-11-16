package com.activitypoints.service;

import com.activitypoints.dto.LoginRequest;
import com.activitypoints.dto.LoginResponse;
import com.activitypoints.model.Student;
import com.activitypoints.model.User;
import com.activitypoints.repository.StudentRepository;
import com.activitypoints.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private JwtService jwtService;
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    public LoginResponse login(LoginRequest request) {
        // Authenticate user
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Verify user type matches
        String expectedRole = request.getUserType().toUpperCase();
        if (!user.getRole().equals(expectedRole)) {
            throw new RuntimeException("Invalid user type");
        }
        
        // Generate token
        String token = jwtService.generateToken(userDetails);
        
        // Get user data based on type
        Object userData = null;
        if ("STUDENT".equals(user.getRole())) {
            Student student = studentRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new RuntimeException("Student profile not found"));
            userData = new com.activitypoints.dto.StudentProfileResponse(
                student.getId(),
                student.getName(),
                student.getRegistrationNumber(),
                student.getEmail(),
                student.getTotalPoints()
            );
        } else {
            userData = user;
        }
        
        return new LoginResponse(token, user.getRole(), userData);
    }
}

