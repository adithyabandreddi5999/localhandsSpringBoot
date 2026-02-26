package com.localhands.controller;

import com.localhands.model.User;
import com.localhands.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
    @Autowired
    private UserService userService;

    @GetMapping
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/test")
    public ResponseEntity<String> testEndpoint() {
        return ResponseEntity.ok("User controller is working!");
    }
    
    @PostMapping("/test-create")
    public ResponseEntity<?> testCreateUser() {
        try {
            User testUser = new User();
            testUser.setName("Test User");
            testUser.setEmail("test@example.com");
            testUser.setPhone("1234567890");
            
            System.out.println("Creating test user with data: " + testUser.getName() + ", " + testUser.getEmail() + ", " + testUser.getPhone());
            
            User savedUser = userService.saveUser(testUser);
            System.out.println("Test user saved successfully with ID: " + savedUser.getId());
            return ResponseEntity.ok(savedUser);
        } catch (Exception e) {
            System.err.println("Error in test create: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Test error: " + e.getMessage());
        }
    }

    @PostMapping
    public ResponseEntity<?> createUser(@RequestBody User user) {
        try {
            System.out.println("=== USER REGISTRATION DEBUG ===");
            System.out.println("Received user data: " + user.getName() + ", " + user.getEmail() + ", " + user.getPhone() + ", password: " + (user.getPassword() != null ? "[PROVIDED]" : "[MISSING]"));
            
            // Basic null checks
            if (user.getName() == null || user.getName().trim().isEmpty()) {
                System.out.println("ERROR: Name is null or empty");
                return ResponseEntity.badRequest().body("Name is required");
            }
            if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
                System.out.println("ERROR: Email is null or empty");
                return ResponseEntity.badRequest().body("Email is required");
            }
            if (user.getPhone() == null || user.getPhone().trim().isEmpty()) {
                System.out.println("ERROR: Phone is null or empty");
                return ResponseEntity.badRequest().body("Phone is required");
            }
            if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
                System.out.println("ERROR: Password is null or empty");
                return ResponseEntity.badRequest().body("Password is required");
            }
            
            System.out.println("All validations passed, attempting to save user...");
            User savedUser = userService.saveUser(user);
            System.out.println("User saved successfully with ID: " + savedUser.getId());
            System.out.println("=== END DEBUG ===");
            return ResponseEntity.ok(savedUser);
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            System.err.println("=== DATABASE INTEGRITY ERROR ===");
            System.err.println("Error: " + e.getMessage());
            System.err.println("Root cause: " + e.getCause());
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Database constraint violation: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("=== GENERAL ERROR ===");
            System.err.println("Error creating user: " + e.getMessage());
            System.err.println("Error class: " + e.getClass().getName());
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Error creating user: " + e.getMessage());
        }
    }
    
    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody LoginRequest loginRequest) {
        try {
            System.out.println("=== USER LOGIN DEBUG ===");
            System.out.println("Login attempt for email: " + loginRequest.getEmail());
            
            User user = userService.findByEmail(loginRequest.getEmail());
            if (user == null) {
                System.out.println("ERROR: User not found with email: " + loginRequest.getEmail());
                return ResponseEntity.badRequest().body("Invalid email or password");
            }
            
            if (!user.getPassword().equals(loginRequest.getPassword())) {
                System.out.println("ERROR: Invalid password for user: " + loginRequest.getEmail());
                return ResponseEntity.badRequest().body("Invalid email or password");
            }
            
            System.out.println("Login successful for user: " + user.getName());
            System.out.println("=== END LOGIN DEBUG ===");
            
            // Return user details without password for security
            LoginResponse response = new LoginResponse();
            response.setId(user.getId());
            response.setName(user.getName());
            response.setEmail(user.getEmail());
            response.setPhone(user.getPhone());
            response.setMessage("Login successful");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("=== LOGIN ERROR ===");
            System.err.println("Error during login: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Login failed: " + e.getMessage());
        }
    }
    
    // Inner classes for login request and response
    public static class LoginRequest {
        private String email;
        private String password;
        
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }
    
    public static class LoginResponse {
        private Long id;
        private String name;
        private String email;
        private String phone;
        private String message;
        
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
    }
}
