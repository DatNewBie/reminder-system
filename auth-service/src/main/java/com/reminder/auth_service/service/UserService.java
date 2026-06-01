package com.reminder.auth_service.service;

import com.reminder.auth_service.dto.UserDto;
import com.reminder.auth_service.entity.User;
import com.reminder.auth_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;

    public UserDto getUserById(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
        
        return new UserDto(user.getId(), user.getEmail(), user.getFullName());
    }
}
