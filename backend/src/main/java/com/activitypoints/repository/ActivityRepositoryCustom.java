package com.activitypoints.repository;

import com.activitypoints.model.Activity;

import java.util.List;

public interface ActivityRepositoryCustom {
    List<Activity> findByStudentRegistrationNumber(String registrationNumber);
}

