package com.yappingx.prediction.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/admin")
@SecurityRequirement(name = "bearer-key")
public class AdminController {

    @GetMapping
    public ResponseEntity<?> admin(){
        log.info("Received request to admin endpoint");
        Map<String,String> map = new HashMap<>();
        map.put("msg","admin endpoint");
        log.debug("Admin endpoint accessed successfully");
        return ResponseEntity.ok(map);
    }

}
