package com.localhands.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.Duration;

@Entity
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private User user;

    @ManyToOne
    private Partner partner;

    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime actualStartTime; // When work actually started
    private LocalDateTime actualEndTime;   // When work actually ended
    private double workedHours;            // Actual hours worked
    private double estimatedHours;         // Initially estimated hours

    @Enumerated(EnumType.STRING)
    private BookingStatus status = BookingStatus.PENDING;

    private String otp;
    private boolean completed;
    private double totalAmount;
    private String description;
    private String serviceType; // Added service type field
    private int rating; // Customer rating out of 5
    private String customerNote; // Customer feedback note

    public void calculateTotalAmount() {
        if (partner != null) {
            double hours = workedHours > 0 ? workedHours : estimatedHours;
            if (hours < 0.5) hours = 0.5; // Minimum 30 minutes billing
            this.totalAmount = hours * partner.getHourlyRate();
        }
    }

    public void calculateWorkedHours() {
        if (actualStartTime != null && actualEndTime != null) {
            Duration duration = Duration.between(actualStartTime, actualEndTime);
            this.workedHours = Math.round(duration.toMinutes() / 60.0 * 100.0) / 100.0; // Round to 2 decimal places
        }
    }

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Partner getPartner() { return partner; }
    public void setPartner(Partner partner) { this.partner = partner; }
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    public LocalDateTime getActualStartTime() { return actualStartTime; }
    public void setActualStartTime(LocalDateTime actualStartTime) { this.actualStartTime = actualStartTime; }
    public LocalDateTime getActualEndTime() { return actualEndTime; }
    public void setActualEndTime(LocalDateTime actualEndTime) { this.actualEndTime = actualEndTime; }
    public double getWorkedHours() { return workedHours; }
    public void setWorkedHours(double workedHours) { this.workedHours = workedHours; }
    public double getEstimatedHours() { return estimatedHours; }
    public void setEstimatedHours(double estimatedHours) { this.estimatedHours = estimatedHours; }
    public BookingStatus getStatus() { return status; }
    public void setStatus(BookingStatus status) { this.status = status; }
    public String getOtp() { return otp; }
    public void setOtp(String otp) { this.otp = otp; }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getServiceType() { return serviceType; }
    public void setServiceType(String serviceType) { this.serviceType = serviceType; }
    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }
    public String getCustomerNote() { return customerNote; }
    public void setCustomerNote(String customerNote) { this.customerNote = customerNote; }
}
