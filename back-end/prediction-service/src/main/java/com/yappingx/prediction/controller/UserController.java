package com.yappingx.prediction.controller;

import com.yappingx.prediction.domain.user.UserRepository;
import com.yappingx.prediction.domain.user.dto.UserDetailsResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("users")
@SecurityRequirement(name = "bearer-key")
public class UserController {

    @Autowired
    private UserRepository repository;

    @GetMapping
    public ResponseEntity<Page<UserDetailsResponse>> listUsers(@PageableDefault(size = 10, sort = {"name"}) Pageable pagination){
        log.info("Received request to list all users with pagination: page={}, size={}",
                 pagination.getPageNumber(), pagination.getPageSize());
        var page = repository.findAll(pagination).map(UserDetailsResponse::new);
        log.debug("Retrieved {} users", page.getContent().size());
        return ResponseEntity.ok(page);
    }

    @GetMapping("/ativos")
    public ResponseEntity<Page<UserDetailsResponse>> listActiveUsers(@PageableDefault(size = 10, sort = {"name"}) Pageable pagination){
        log.info("Received request to list active users with pagination: page={}, size={}",
                 pagination.getPageNumber(), pagination.getPageSize());
        var page = repository.findAllByActiveTrue(pagination).map(UserDetailsResponse::new);
        log.debug("Retrieved {} active users", page.getContent().size());
        return ResponseEntity.ok(page);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDetailsResponse> getUser(@PathVariable(name = "id") Long id){
        log.info("Received request to get user with id: {}", id);
        var user = repository.getReferenceById(id);
        log.debug("Retrieved user: {}", user.getName());
        return ResponseEntity.ok(new UserDetailsResponse(user));
    }

}
