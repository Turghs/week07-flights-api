package com.tuapi.api.controller;

import com.tuapi.api.config.JwtUtil;
import com.tuapi.api.dto.AuthTokenDTO;
import com.tuapi.api.dto.LoginDTO;
import com.tuapi.api.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }
    @PostMapping("/login")
    public ResponseEntity<AuthTokenDTO> login(@RequestBody LoginDTO dto) {
        if (dto == null || dto.email() == null || dto.password() == null) {
            return ResponseEntity.badRequest().build();
        }
        if (!userService.loginOk(dto.email(), dto.password())) {
            return ResponseEntity.badRequest().build();
        }
        String token = JwtUtil.generate(dto.email());
        return ResponseEntity.ok(new AuthTokenDTO(token));
    }
}