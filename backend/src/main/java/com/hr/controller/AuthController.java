package com.hr.controller;

import com.hr.dto.request.LoginRequest;
import com.hr.dto.request.RegisterRequest;
import com.hr.dto.response.JwtResponse;
import com.hr.entity.User;
import com.hr.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @Autowired
    private AuthService authService;
    
    @PostMapping("/login")
    public ResponseEntity<JwtResponse> login(@Valid @RequestBody LoginRequest request) {
        JwtResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/register")
    public ResponseEntity<String> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return ResponseEntity.ok("注册成功");
    }
    
    @GetMapping("/me")
    public ResponseEntity<User> getCurrentUser() {
        User user = authService.getCurrentUser();
        return ResponseEntity.ok(user);
    }
    
    @GetMapping("/test")
    public ResponseEntity<String> test() {
        return ResponseEntity.ok("Test endpoint is working!");
    }
    
    @PostMapping("/test-post")
    public ResponseEntity<String> testPost(@RequestBody String body) {
        return ResponseEntity.ok("POST endpoint is working! Body: " + body);
    }
    
    @PostMapping("/login-test")
    public ResponseEntity<String> loginTest(@RequestBody LoginRequest request) {
        try {
            return ResponseEntity.ok("Login request received: username=" + request.getUsername() + ", password=" + request.getPassword());
        } catch (Exception e) {
            return ResponseEntity.ok("Error: " + e.getMessage());
        }
    }
    
    @GetMapping("/encode-password")
    public ResponseEntity<String> encodePassword(@RequestParam String password) {
        String encoded = authService.encodePassword(password);
        return ResponseEntity.ok(encoded);
    }
}