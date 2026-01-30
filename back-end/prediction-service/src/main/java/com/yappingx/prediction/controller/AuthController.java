package com.yappingx.prediction.controller;

import com.yappingx.prediction.domain.user.dto.UserLoginRequest;
import com.yappingx.prediction.infra.security.UserDetailsImpl;
import com.yappingx.prediction.domain.user.dto.UserDetailsResponse;
import com.yappingx.prediction.domain.user.dto.UserRegistrationRequest;
import com.yappingx.prediction.infra.security.TokenDataResponse;
import com.yappingx.prediction.infra.security.TokenService;
import com.yappingx.prediction.service.UserService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager manager;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public ResponseEntity<TokenDataResponse> login(@RequestBody @Valid UserLoginRequest data){
        log.info("Received login request for user: {}", data.email());
        var authenticationToken = new UsernamePasswordAuthenticationToken(data.email(), data.password());
        var authentication = manager.authenticate(authenticationToken);
        var jwtToken = tokenService.generateToken((UserDetailsImpl) authentication.getPrincipal());
        log.info("Successfully authenticated user: {}", data.email());
        return ResponseEntity.ok(new TokenDataResponse(jwtToken));
    }

    @PostMapping("/create-user")
    public ResponseEntity<UserDetailsResponse> createUser(@RequestBody @Valid UserRegistrationRequest userRegistrationRequest) {
        log.info("Received request to create user: {}", userRegistrationRequest.name());
        UserDetailsResponse response = userService.createUser(userRegistrationRequest);
        log.info("Successfully created user: {}", userRegistrationRequest.name());
        return ResponseEntity.ok(response);
    }
}
