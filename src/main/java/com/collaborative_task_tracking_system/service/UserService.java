package com.collaborative_task_tracking_system.service;

import com.collaborative_task_tracking_system.dto.user.UpdateProfileRequest;
import com.collaborative_task_tracking_system.dto.user.UserResponse;
import com.collaborative_task_tracking_system.entity.AppUser;
import com.collaborative_task_tracking_system.mapper.ResponseMapper;
import com.collaborative_task_tracking_system.repository.UserRepository;
import com.collaborative_task_tracking_system.security.CurrentUserService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final CurrentUserService currentUserService;
    private final UserRepository userRepository;
    private final ResponseMapper mapper;

    public UserService(CurrentUserService currentUserService, UserRepository userRepository, ResponseMapper mapper) {
        this.currentUserService = currentUserService;
        this.userRepository = userRepository;
        this.mapper = mapper;
    }

    public UserResponse getMyProfile() {
        return mapper.toUserResponse(currentUserService.getCurrentUser());
    }

    public UserResponse updateMyProfile(UpdateProfileRequest request) {
        AppUser user = currentUserService.getCurrentUser();
        String email = request.email().trim().toLowerCase();
        if (!user.getEmail().equalsIgnoreCase(email) && userRepository.existsByEmailIgnoreCase(email)) {
            throw new BadCredentialsException("Email already in use");
        }
        user.setFullName(request.fullName().trim());
        user.setEmail(email);
        return mapper.toUserResponse(userRepository.save(user));
    }
}

