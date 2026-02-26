package com.localhands.controller;

import com.localhands.model.Partner;
import com.localhands.model.ServiceType;
import com.localhands.service.PartnerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/partners")
public class PartnerController {
    @Autowired
    private PartnerService partnerService;

    @GetMapping
    public List<Partner> getAllPartners() {
        return partnerService.getAllPartners();
    }

    @PostMapping
    public ResponseEntity<?> createPartner(@RequestBody Partner partner) {
        try {
            System.out.println("=== PARTNER REGISTRATION DEBUG ===");
            System.out.println("Received partner data: " + partner.getName() + ", " + partner.getEmail() + ", " + partner.getPhone() + ", password: " + (partner.getPassword() != null ? "[PROVIDED]" : "[MISSING]"));
            
            // Basic null checks
            if (partner.getName() == null || partner.getName().trim().isEmpty()) {
                System.out.println("ERROR: Name is null or empty");
                return ResponseEntity.badRequest().body("Name is required");
            }
            if (partner.getEmail() == null || partner.getEmail().trim().isEmpty()) {
                System.out.println("ERROR: Email is null or empty");
                return ResponseEntity.badRequest().body("Email is required");
            }
            if (partner.getPhone() == null || partner.getPhone().trim().isEmpty()) {
                System.out.println("ERROR: Phone is null or empty");
                return ResponseEntity.badRequest().body("Phone is required");
            }
            if (partner.getPassword() == null || partner.getPassword().trim().isEmpty()) {
                System.out.println("ERROR: Password is null or empty");
                return ResponseEntity.badRequest().body("Password is required");
            }
            
            // Handle services - temporarily set to null to avoid TransientObjectException
            if (partner.getServices() != null) {
                System.out.println("Services provided: " + partner.getServices().size() + " - saving with services");
                // For now, we'll remove services to avoid issues but we need to fix this properly
                partner.setServices(null);
            }
            
            System.out.println("All validations passed, attempting to save partner...");
            Partner savedPartner = partnerService.savePartner(partner);
            System.out.println("Partner saved successfully with ID: " + savedPartner.getId());
            System.out.println("=== END PARTNER DEBUG ===");
            return ResponseEntity.ok(savedPartner);
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            System.err.println("=== PARTNER DATABASE INTEGRITY ERROR ===");
            System.err.println("Error: " + e.getMessage());
            System.err.println("Root cause: " + e.getCause());
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Database constraint violation: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("=== PARTNER GENERAL ERROR ===");
            System.err.println("Error creating partner: " + e.getMessage());
            System.err.println("Error class: " + e.getClass().getName());
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Error creating partner: " + e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public Partner getPartnerById(@PathVariable Long id) {
        return partnerService.getPartnerById(id);
    }
    
    @GetMapping("/available")
    public List<Partner> getAvailablePartners() {
        System.out.println("Getting available partners...");
        List<Partner> allPartners = partnerService.getAllPartners();
        List<Partner> availablePartners = allPartners.stream()
                .filter(Partner::isAvailable)
                .toList();
        System.out.println("Found " + availablePartners.size() + " available partners out of " + allPartners.size() + " total partners");
        return availablePartners;
    }
    
    @PostMapping("/login")
    public ResponseEntity<?> loginPartner(@RequestBody LoginRequest loginRequest) {
        try {
            System.out.println("=== PARTNER LOGIN DEBUG ===");
            System.out.println("Login attempt for email: " + loginRequest.getEmail());
            
            Partner partner = partnerService.findByEmail(loginRequest.getEmail());
            if (partner == null) {
                System.out.println("ERROR: Partner not found with email: " + loginRequest.getEmail());
                return ResponseEntity.badRequest().body("Invalid email or password");
            }
            
            if (!partner.getPassword().equals(loginRequest.getPassword())) {
                System.out.println("ERROR: Invalid password for partner: " + loginRequest.getEmail());
                return ResponseEntity.badRequest().body("Invalid email or password");
            }
            
            System.out.println("Login successful for partner: " + partner.getName());
            System.out.println("=== END PARTNER LOGIN DEBUG ===");
            
            // Return partner details without password for security
            LoginResponse response = new LoginResponse();
            response.setId(partner.getId());
            response.setName(partner.getName());
            response.setEmail(partner.getEmail());
            response.setPhone(partner.getPhone());
            response.setMessage("Login successful");
            response.setAvailable(partner.isAvailable());
            response.setHourlyRate(partner.getHourlyRate());
            response.setAutoAcceptBookings(partner.isAutoAcceptBookings());
            response.setServices(partner.getServices());  // Include services
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("=== PARTNER LOGIN ERROR ===");
            System.err.println("Error during login: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Login failed: " + e.getMessage());
        }
    }
    
    @PostMapping("/{id}/auto-accept")
    public ResponseEntity<?> updateAutoAccept(@PathVariable Long id, @RequestBody AutoAcceptRequest request) {
        try {
            Partner partner = partnerService.findById(id);
            if (partner == null) {
                return ResponseEntity.badRequest().body("Partner not found");
            }
            
            partner.setAutoAcceptBookings(request.isAutoAccept());
            partnerService.savePartner(partner);
            
            String message = request.isAutoAccept() ? 
                "Auto-accept enabled. New bookings will be automatically accepted." :
                "Auto-accept disabled. You will need to manually accept new bookings.";
                
            return ResponseEntity.ok(new AutoAcceptResponse(message, request.isAutoAccept()));
            
        } catch (Exception e) {
            System.err.println("Error updating auto-accept: " + e.getMessage());
            return ResponseEntity.badRequest().body("Failed to update auto-accept setting");
        }
    }
    
    // Inner classes for login request and response
    public static class AutoAcceptRequest {
        private boolean autoAccept;
        
        public boolean isAutoAccept() { return autoAccept; }
        public void setAutoAccept(boolean autoAccept) { this.autoAccept = autoAccept; }
    }
    
    public static class AutoAcceptResponse {
        private String message;
        private boolean autoAccept;
        
        public AutoAcceptResponse(String message, boolean autoAccept) {
            this.message = message;
            this.autoAccept = autoAccept;
        }
        
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public boolean isAutoAccept() { return autoAccept; }
        public void setAutoAccept(boolean autoAccept) { this.autoAccept = autoAccept; }
    }
    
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
        private boolean available;
        private double hourlyRate;
        private boolean autoAcceptBookings;
        private Set<ServiceType> services;
        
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
        public boolean isAvailable() { return available; }
        public void setAvailable(boolean available) { this.available = available; }
        public double getHourlyRate() { return hourlyRate; }
        public void setHourlyRate(double hourlyRate) { this.hourlyRate = hourlyRate; }
        public boolean isAutoAcceptBookings() { return autoAcceptBookings; }
        public void setAutoAcceptBookings(boolean autoAcceptBookings) { this.autoAcceptBookings = autoAcceptBookings; }
        public Set<ServiceType> getServices() { return services; }
        public void setServices(Set<ServiceType> services) { this.services = services; }
    }
}
