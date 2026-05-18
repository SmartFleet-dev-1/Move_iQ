package com.edutech.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.web.bind.annotation.*;

import com.edutech.dto.CaptchaResponse;
import com.edutech.dto.LoginRequest;
import com.edutech.dto.LoginResponse;
import com.edutech.entity.Role;
import com.edutech.entity.User;
import com.edutech.service.CaptchaService;
import com.edutech.service.UserService;
import com.edutech.util.JwtUtil;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private CaptchaService captchaService;

    @GetMapping("/captcha")
    public ResponseEntity<CaptchaResponse> getCaptcha() {
        return ResponseEntity.ok(captchaService.generateCaptcha());
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody User user) {
        try {
            if (user.getRole() == Role.DRIVER && user.getCompanyName() != null
                    && !user.getCompanyName().isEmpty()) {
                List<String> companies = userService.getCompanyNames();
                if (!companies.contains(user.getCompanyName())) {
                    Map<String, Object> response = new HashMap<>();
                    response.put("message", "Invalid company name. Please select a valid company.");
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
                }
            }

            if (user.getRole() == Role.ADMIN) {
                if (user.getCompanyName() == null || user.getCompanyName().trim().isEmpty()) {
                    Map<String, Object> response = new HashMap<>();
                    response.put("message", "Company name is required for Admin registration.");
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
                }
            }

            User registered = userService.registerUser(user);
            return ResponseEntity.status(HttpStatus.CREATED).body(registered);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {

        boolean captchaValid = captchaService.validateCaptcha(
                request.getCaptchaId(),
                request.getCaptchaAnswer()
        );

        if (!captchaValid) {
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Invalid captcha. Please try again.");
            response.put("type", "CAPTCHA_ERROR");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(),
                            request.getPassword()
                    )
            );

            String token = jwtUtil.generateToken(request.getUsername());
            User user = userService.findByUsername(request.getUsername());

            String roleName = "ADMIN";
            if (user.getRole() != null) {
                roleName = user.getRole().name();
            }

            return ResponseEntity.ok(
                    new LoginResponse(token, roleName, user.getUsername(), user.getCompanyName())
            );

        } catch (AuthenticationException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Invalid username or password");
            response.put("type", "INVALID_CREDENTIALS");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
    }

    @GetMapping("/companies")
    public ResponseEntity<List<String>> getCompanies() {
        return ResponseEntity.ok(userService.getCompanyNames());
    }

    @GetMapping("/user")
    public ResponseEntity<?> getUser(@AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not authenticated");
        }
        User user = userService.findByUsername(userDetails.getUsername());
        return ResponseEntity.ok(user);
    }
}