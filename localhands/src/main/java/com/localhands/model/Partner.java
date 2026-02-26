package com.localhands.model;

import jakarta.persistence.*;
import java.util.Set;

@Entity
public class Partner {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String phone;
    private String email;
    private String password;
    private boolean available;
    private double hourlyRate;
    private boolean autoAcceptBookings = false; // New field for auto-acceptance
    private double averageRating = 0.0; // Average customer rating
    private int totalRatings = 0; // Total number of ratings received

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "partner_service",
        joinColumns = @JoinColumn(name = "partner_id"),
        inverseJoinColumns = @JoinColumn(name = "service_id")
    )
    private Set<ServiceType> services;

    public double getHourlyRate() {
        return hourlyRate;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
    public void setHourlyRate(double hourlyRate) { this.hourlyRate = hourlyRate; }
    public boolean isAutoAcceptBookings() { return autoAcceptBookings; }
    public void setAutoAcceptBookings(boolean autoAcceptBookings) { this.autoAcceptBookings = autoAcceptBookings; }
    public double getAverageRating() { return averageRating; }
    public void setAverageRating(double averageRating) { this.averageRating = averageRating; }
    public int getTotalRatings() { return totalRatings; }
    public void setTotalRatings(int totalRatings) { this.totalRatings = totalRatings; }
    public Set<ServiceType> getServices() { return services; }
    public void setServices(Set<ServiceType> services) { this.services = services; }
}
