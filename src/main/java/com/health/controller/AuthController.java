package com.health.controller;

import com.health.dto.AuthResponse;
import com.health.dto.LoginRequest;
import com.health.dto.RegisterRequest;
import com.health.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*", methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.OPTIONS})
public class AuthController {

    @Autowired
    private UserService userService;

    /**
     * Test endpoint to verify controller is working
     * @return ResponseEntity with test message
     */
    @GetMapping("/test")
    @CrossOrigin(origins = "*")
    public ResponseEntity<String> test() {
        return ResponseEntity.ok("Auth Controller is working!");
    }

    /**
     * Register a new user
     * @param request the registration request
     * @return ResponseEntity with AuthResponse
     */
    @PostMapping("/register")
    @CrossOrigin(origins = "*")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = userService.register(request);
        
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Login user
     * @param request the login request
     * @param session the HTTP session
     * @return ResponseEntity with AuthResponse
     */
    @PostMapping("/login")
    @CrossOrigin(origins = "*")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request, HttpSession session) {
        AuthResponse response = userService.login(request);
        
        if (response.isSuccess()) {
            // Set session attributes for the logged-in user
            session.setAttribute("userId", response.getUser().getId());
            session.setAttribute("userName", response.getUser().getName());
            session.setAttribute("userEmail", response.getUser().getEmail());
            
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Health check endpoint
     * @return ResponseEntity with status message
     */
    @GetMapping("/health")
    @CrossOrigin(origins = "*")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Auth System is running!");
    }
} 