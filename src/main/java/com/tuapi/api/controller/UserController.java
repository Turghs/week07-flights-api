package com.tuapi.api.controller;

import com.tuapi.api.dto.NewIdDTO;
import com.tuapi.api.dto.RegisterUserDTO;
import com.tuapi.api.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }
    @PostMapping("/register")
    public ResponseEntity<NewIdDTO> register(@RequestBody RegisterUserDTO dto) {
        try {
            return ResponseEntity.status(201).body(userService.register(dto));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().build();
        }
    }
}