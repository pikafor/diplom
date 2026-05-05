package com.diplom.diplom.service;

import com.diplom.diplom.dto.request.RegisterRequest;
import com.diplom.diplom.dto.response.UserProfileResponse;
import com.diplom.diplom.entity.User;

public interface UserService {

    User register(RegisterRequest request);

    User findByUsername(String username);

    User findById(Long id);

    UserProfileResponse getUserProfile(User user);

    void updateLastActive(User user);
}