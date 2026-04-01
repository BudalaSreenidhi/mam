package com.edutech.logisticsmanagementandtrackingsystem.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.edutech.logisticsmanagementandtrackingsystem.dto.LoginRequest;
import com.edutech.logisticsmanagementandtrackingsystem.dto.LoginResponse;
import com.edutech.logisticsmanagementandtrackingsystem.entity.User;
import com.edutech.logisticsmanagementandtrackingsystem.jwt.JwtUtil;
import com.edutech.logisticsmanagementandtrackingsystem.repository.UserRepository;
import com.edutech.logisticsmanagementandtrackingsystem.service.UserService;

import java.util.HashMap;
import java.util.Map;

import org.springframework.security.authentication.BadCredentialsException;

@RestController
@RequestMapping("/api")
public class RegisterAndLoginController {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public RegisterAndLoginController(UserService userService,
                                      AuthenticationManager authenticationManager,
                                      JwtUtil jwtUtil,
                                      UserRepository userRepository,
                                      PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /* ================= REGISTER ================= */

    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> registerUser(@RequestBody User user) {
        try {
            if (userRepository.findByUsername(user.getUsername()) != null) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Username already exists"));
            }

            if (userRepository.findByEmail(user.getEmail()) != null) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Email already registered"));
            }

            User registeredUser = userService.registerUser(user);

            if (registeredUser == null) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Registration failed"));
            }

            return ResponseEntity.ok(
                    Map.of("message", "User registered successfully")
            );

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("message", "Registration failed: " + e.getMessage()));
        }
    }

    /* ================= LOGIN ================= */

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> loginUser(@RequestBody LoginRequest loginRequest) {

        try {
            User user = userRepository.findByUsername(loginRequest.getUsername());
            if (user == null) {
                throw new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid username or password"
                );
            }

            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword()
                    )
            );

            UserDetails userDetails =
                    userService.loadUserByUsername(loginRequest.getUsername());
            String token = jwtUtil.generateToken(userDetails.getUsername());

            return ResponseEntity.ok(
                    new LoginResponse(
                            token,
                            user.getUsername(),
                            user.getEmail(),
                            user.getRole(),
                            user.getId()
                    )
            );

        } catch (BadCredentialsException e) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid username or password"
            );
        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Login failed: " + e.getMessage()
            );
        }
    }

    /* ================= CREATE DEFAULT ADMIN ================= */

    @PostMapping("/create-admin")
    public ResponseEntity<String> createAdmin() {
        try {
            User existingAdmin = userRepository.findByUsername("admin");
            if (existingAdmin != null) {
                return ResponseEntity.badRequest().body("Admin already exists");
            }

            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setEmail("admin@logitrack.com");
            admin.setRole("ADMIN");
            admin.setEnabled(true);

            userRepository.save(admin);

            return ResponseEntity.ok("Admin created successfully");

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Failed to create admin: " + e.getMessage());
        }
    }

    /* ================= VERIFY PASSWORD (DEBUG TOOL) ================= */

    @PostMapping("/verify-password")
    public ResponseEntity<Map<String, Boolean>> verifyPassword(
            @RequestBody Map<String, String> request) {

        try {
            String username = request.get("username");
            String password = request.get("password");

            User user = userRepository.findByUsername(username);
            if (user == null) {
                return ResponseEntity.ok(Map.of("valid", false));
            }

            boolean matches =
                    passwordEncoder.matches(password, user.getPassword());

            return ResponseEntity.ok(Map.of("valid", matches));

        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("valid", false));
        }
    }
}