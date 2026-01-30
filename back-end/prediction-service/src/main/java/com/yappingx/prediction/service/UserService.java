package com.yappingx.prediction.service;

import com.yappingx.prediction.domain.exception.ValidationException;
import com.yappingx.prediction.domain.profile.Profile;
import com.yappingx.prediction.domain.profile.dto.ProfileData;
import com.yappingx.prediction.domain.profile.ProfileRepository;
import com.yappingx.prediction.domain.user.User;
import com.yappingx.prediction.domain.user.UserRepository;
import com.yappingx.prediction.domain.user.dto.UserDetailsResponse;
import com.yappingx.prediction.domain.user.dto.UserRegistrationRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ProfileRepository profileRepository;

    public UserDetailsResponse createUser(UserRegistrationRequest createUserRequest) {
        log.info("Creating new user: {}", createUserRequest.name());

        if (userRepository.existsByEmail(createUserRequest.email())) {
            log.warn("Attempt to create user with existing email: {}", createUserRequest.email());
            throw new ValidationException("Já existe um usuário com o mesmo email");
        }

        String encodedPassword = passwordEncoder.encode(createUserRequest.password());
        log.debug("Encoded password for user: {}", createUserRequest.name());

        User user = new User();
        user.setName(createUserRequest.name());
        user.setEmail(createUserRequest.email());
        user.setPassword(encodedPassword);
        user.setProfiles(Set.of(findUserProfile()));

        User createdUser = userRepository.save(user);
        log.info("Successfully created user: {}", createdUser.getName());

        Set<ProfileData> createdUserProfileData = createdUser
                .getProfiles()
                .stream()
                .map(p -> new ProfileData(p.getId(),p.getName()))
                .collect(Collectors.toSet());

        UserDetailsResponse response = new UserDetailsResponse(createdUser.getId(), createdUser.getName(), createdUser.getEmail(),createdUser.isActive(),createdUserProfileData);
        log.debug("Returning user details for: {}", createdUser.getName());
        return response;
    }

    private Profile findUserProfile() {
        log.debug("Finding user profile ROLE_USER");
        return profileRepository.findByName("ROLE_USER")
                .orElseThrow(() -> {
                    log.error("User profile ROLE_USER not found");
                    return new RuntimeException("Perfil não encontrado");
                });
    }

}
