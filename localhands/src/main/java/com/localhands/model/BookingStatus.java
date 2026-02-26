package com.localhands.model;

public enum BookingStatus {
    PENDING,          // Customer created booking, waiting for partner acceptance
    PARTNER_REVIEW,   // Partner reviewing booking details
    CONFIRMED,        // Partner accepted the booking
    IN_PROGRESS,      // Work has started
    COMPLETED,        // Work completed, waiting for rating
    RATED,           // Customer has rated the service
    CANCELLED
}