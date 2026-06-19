package com.example.examportal.service;

import com.example.examportal.entity.User;

public interface UserService 
{
    boolean registerUser(User user);
    User loginUser(String email, String password);
}
