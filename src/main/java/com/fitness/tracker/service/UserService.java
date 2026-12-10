package com.fitness.tracker.service;

import com.fitness.tracker.dto.request.CreateUserRequest;
import com.fitness.tracker.dto.request.UpdateUserRequest;
import com.fitness.tracker.dto.response.UserResponse;
import com.fitness.tracker.entity.User;
import com.fitness.tracker.exception.DuplicateResourceException;
import com.fitness.tracker.exception.ResourceNotFoundException;
import com.fitness.tracker.mapper.UserMapper;
import com.fitness.tracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        ensureUsernameIsFree(request.username());
        ensureEmailIsFree(request.email());
        User savedUser = userRepository.save(userMapper.toEntity(request));
        return userMapper.toResponse(savedUser);
    }

    public UserResponse getUser(Long userId) {
        return userMapper.toResponse(getUserEntity(userId));
    }

    @Transactional
    public UserResponse updateUser(Long userId, UpdateUserRequest request) {
        User user = getUserEntity(userId);
        userMapper.updateEntity(request, user);
        return userMapper.toResponse(user);
    }

    public User getUserEntity(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
    }

    public void ensureUserExists(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User", userId);
        }
    }

    private void ensureUsernameIsFree(String username) {
        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new DuplicateResourceException("User", "username", username);
        }
    }

    private void ensureEmailIsFree(String email) {
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("User", "email", email);
        }
    }
}
