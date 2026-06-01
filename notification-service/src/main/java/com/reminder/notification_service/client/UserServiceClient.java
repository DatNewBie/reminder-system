package com.reminder.notification_service.client;

import com.reminder.notification_service.dto.UserDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserServiceClient {

    private final RestTemplate restTemplate;

    @Value("${auth.service.url:http://localhost:8081}")
    private String authServiceUrl;

    public UserDto getUserById(UUID userId) {
        try {
            String url = authServiceUrl + "/api/internal/users/" + userId;
            log.debug("Fetching user from auth-service: {}", url);
            return restTemplate.getForObject(url, UserDto.class);
        } catch (Exception e) {
            log.error("Failed to fetch user with id: {}", userId, e);
            throw new RuntimeException("Failed to fetch user data", e);
        }
    }
}
