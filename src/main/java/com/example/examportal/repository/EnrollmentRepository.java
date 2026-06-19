package com.example.examportal.repository;

import com.example.examportal.entity.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Integer> 
{
    List<Enrollment> findByUserId(int userId);
    boolean existsByUserIdAndExamName(int userId, String examName);
}
