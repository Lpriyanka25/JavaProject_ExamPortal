package com.example.examportal.service;

import com.example.examportal.entity.Enrollment;
import java.util.List;
import java.util.Optional;

public interface EnrollmentService 
{
    boolean enrollUser(Enrollment enrollment);
    List<Enrollment> getEnrollmentsByUserId(int userId);
    Optional<Enrollment> getEnrollmentById(int id);
    boolean updateEnrollment(int id, String newExamName, String newExamCategory);
    boolean deleteEnrollment(int id);
    boolean isAlreadyEnrolled(int userId, String examName);
}
