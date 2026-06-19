package com.example.examportal.serviceimpl;

import com.example.examportal.entity.Enrollment;
import com.example.examportal.repository.EnrollmentRepository;
import com.example.examportal.service.EnrollmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EnrollmentServiceImpl implements EnrollmentService {

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Override
    public boolean enrollUser(Enrollment enrollment) {
        try {
            enrollmentRepository.save(enrollment);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public List<Enrollment> getEnrollmentsByUserId(int userId) {
        return enrollmentRepository.findByUserId(userId);
    }

    @Override
    public Optional<Enrollment> getEnrollmentById(int id) {
        return enrollmentRepository.findById(id);
    }

    @Override
    public boolean updateEnrollment(int id, String newExamName, String newExamCategory) {
        try {
            Optional<Enrollment> optional = enrollmentRepository.findById(id);
            if (optional.isPresent()) {
                Enrollment enrollment = optional.get();
                enrollment.setExamName(newExamName);
                enrollment.setExamCategory(newExamCategory);
                enrollmentRepository.save(enrollment);
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean deleteEnrollment(int id) {
        try {
            enrollmentRepository.deleteById(id);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean isAlreadyEnrolled(int userId, String examName) {
        return enrollmentRepository.existsByUserIdAndExamName(userId, examName);
    }
}
