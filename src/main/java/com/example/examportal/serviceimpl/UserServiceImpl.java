package com.example.examportal.serviceimpl;

import com.example.examportal.entity.User;
import com.example.examportal.repository.UserRepository;
import com.example.examportal.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public boolean registerUser(User user) {
        try {
            
            User existing = userRepository.findByEmail(user.getEmail());
            if (existing != null) return false;
            userRepository.save(user);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public User loginUser(String email, String password) {
        try {
            return userRepository.findByEmailAndPassword(email, password);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
