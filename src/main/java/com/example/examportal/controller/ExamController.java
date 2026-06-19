package com.example.examportal.controller;

import com.example.examportal.entity.Enrollment;
import com.example.examportal.entity.User;
import com.example.examportal.service.EnrollmentService;
import com.example.examportal.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Controller
public class ExamController {

    @Autowired
    private UserService userService;

    @Autowired
    private EnrollmentService enrollmentService;
    

    @GetMapping("/register")
    public String showRegisterPage(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/registerForm")
    public String submitRegisterForm(@ModelAttribute("user") User user, Model model) {
        boolean status = userService.registerUser(user);
        if (status) {
            model.addAttribute("successMsg", "Registration successful! Please login.");
        } else {
            model.addAttribute("errorMsg", "Registration failed. Email may already be in use.");
        }
        model.addAttribute("user", new User());
        return "register";
    }

    
    @GetMapping("/login")
    public String showLoginPage() {
        return "login";
    }

    @PostMapping("/loginForm")
    public String submitLoginForm(@RequestParam("email") String email,
                                  @RequestParam("password") String password,
                                  HttpSession session, Model model) {
        User user = userService.loginUser(email, password);
        if (user != null) {
            session.setAttribute("loggedInUser", user);
            return "redirect:/dashboard";
        } else {
            model.addAttribute("errorMsg", "Invalid email or password. Please try again.");
            return "login";
        }
    }

    
    @GetMapping("/dashboard")
    public String showDashboard(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) return "redirect:/login";
        List<Enrollment> enrollments = enrollmentService.getEnrollmentsByUserId(user.getId());
        model.addAttribute("user", user);
        model.addAttribute("enrollments", enrollments);
        return "dashboard";
    }

   
    @GetMapping("/exams")
    public String showExamsPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) return "redirect:/login";

        // Pass enrolled exam names so the page can disable already-enrolled exams
        List<Enrollment> enrollments = enrollmentService.getEnrollmentsByUserId(user.getId());
        model.addAttribute("user", user);
        model.addAttribute("enrollments", enrollments);
        return "exams";
    }

    
    @PostMapping("/enroll")
    public String enrollForExam(@RequestParam("examName") String examName,
                                @RequestParam("examCategory") String examCategory,
                                HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) return "redirect:/login";

        List<Enrollment> enrollments = enrollmentService.getEnrollmentsByUserId(user.getId());

        
        if (enrollmentService.isAlreadyEnrolled(user.getId(), examName)) 
        {
            model.addAttribute("errorMsg", "You are already enrolled in " + examName + "!");
            model.addAttribute("user", user);
            model.addAttribute("enrollments", enrollments);
            return "exams";
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setUserId(user.getId());
        enrollment.setUserName(user.getName());
        enrollment.setExamName(examName);
        enrollment.setExamCategory(examCategory);

        boolean status = enrollmentService.enrollUser(enrollment);
        model.addAttribute("user", user);
        model.addAttribute("enrollments", enrollmentService.getEnrollmentsByUserId(user.getId()));
        if (status) {
            model.addAttribute("successMsg", "Successfully enrolled in " + examName + "!");
        } else {
            model.addAttribute("errorMsg", "Enrollment failed. Please try again.");
        }
        return "exams";
    }

    
    @GetMapping("/enrollment/edit/{id}")
    public String showUpdateForm(@PathVariable("id") int id,
                                 HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) return "redirect:/login";

        Optional<Enrollment> optional = enrollmentService.getEnrollmentById(id);
        if (optional.isEmpty()) return "redirect:/dashboard";

        Enrollment enrollment = optional.get();
        if (enrollment.getUserId() != user.getId()) return "redirect:/dashboard";

        model.addAttribute("user", user);
        model.addAttribute("enrollment", enrollment);
        return "update-enrollment";
    }

    
    @PostMapping("/enrollment/update")
    public String updateEnrollment(@RequestParam("enrollmentId") int enrollmentId,
                                   @RequestParam("examName") String examName,
                                   @RequestParam("examCategory") String examCategory,
                                   HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) return "redirect:/login";

        Optional<Enrollment> optional = enrollmentService.getEnrollmentById(enrollmentId);
        if (optional.isEmpty() || optional.get().getUserId() != user.getId()) {
            return "redirect:/dashboard";
        }

        
        boolean alreadyExists = enrollmentService.isAlreadyEnrolled(user.getId(), examName);
        boolean isSameRecord = optional.get().getExamName().equals(examName);

        if (alreadyExists && !isSameRecord) {
            model.addAttribute("user", user);
            model.addAttribute("enrollment", optional.get());
            model.addAttribute("errorMsg", "You are already enrolled in " + examName + ". Please choose a different exam.");
            return "update-enrollment";
        }

        boolean status = enrollmentService.updateEnrollment(enrollmentId, examName, examCategory);
        List<Enrollment> enrollments = enrollmentService.getEnrollmentsByUserId(user.getId());
        model.addAttribute("user", user);
        model.addAttribute("enrollments", enrollments);
        if (status) {
            model.addAttribute("successMsg", "Enrollment updated to " + examName + " successfully!");
        } else {
            model.addAttribute("errorMsg", "Update failed. Please try again.");
        }
        return "dashboard";
    }

   
    @PostMapping("/enrollment/delete/{id}")
    public String deleteEnrollment(@PathVariable("id") int id,
                                   HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) return "redirect:/login";

        Optional<Enrollment> optional = enrollmentService.getEnrollmentById(id);
        if (optional.isEmpty() || optional.get().getUserId() != user.getId()) {
            return "redirect:/dashboard";
        }

        String deletedExam = optional.get().getExamName();
        boolean status = enrollmentService.deleteEnrollment(id);
        List<Enrollment> enrollments = enrollmentService.getEnrollmentsByUserId(user.getId());
        model.addAttribute("user", user);
        model.addAttribute("enrollments", enrollments);
        if (status) {
            model.addAttribute("successMsg", "Successfully unenrolled from " + deletedExam + ".");
        } else {
            model.addAttribute("errorMsg", "Could not remove enrollment. Please try again.");
        }
        return "dashboard";
    }

    
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}