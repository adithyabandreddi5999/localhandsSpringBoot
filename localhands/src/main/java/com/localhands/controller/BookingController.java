package com.localhands.controller;

import com.localhands.model.Booking;
import com.localhands.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {
    @Autowired
    private BookingService bookingService;

    @GetMapping
    public List<Booking> getAllBookings() {
        return bookingService.getAllBookings();
    }

    @PostMapping
    public Booking createBooking(@RequestBody Booking booking) {
        try {
            System.out.println("=== BOOKING CREATION DEBUG ===");
            System.out.println("Received booking request:");
            System.out.println("User ID: " + (booking.getUser() != null ? booking.getUser().getId() : "null"));
            System.out.println("Partner ID: " + (booking.getPartner() != null ? booking.getPartner().getId() : "null"));
            System.out.println("Start Time: " + booking.getStartTime());
            System.out.println("Description: " + booking.getDescription());
            
            Booking savedBooking = bookingService.saveBooking(booking);
            
            System.out.println("Booking created successfully with ID: " + savedBooking.getId());
            System.out.println("OTP: " + savedBooking.getOtp());
            System.out.println("Status: " + savedBooking.getStatus());
            System.out.println("=== END BOOKING DEBUG ===");
            
            return savedBooking;
        } catch (Exception e) {
            System.err.println("=== BOOKING ERROR ===");
            System.err.println("Error creating booking: " + e.getMessage());
            e.printStackTrace();
            System.err.println("=== END BOOKING ERROR ===");
            throw e;
        }
    }

    @PostMapping("/{id}/complete")
    public Booking completeBooking(@PathVariable Long id, @RequestParam String otp) {
        return bookingService.completeBooking(id, otp);
    }
    
    @PostMapping("/{id}/start")
    public Booking startWork(@PathVariable Long id) {
        System.out.println("Starting work for booking ID: " + id);
        return bookingService.startWork(id);
    }
    
    @GetMapping("/partner/{partnerId}")
    public List<Booking> getPartnerBookings(@PathVariable Long partnerId) {
        // This endpoint can be used to get bookings for a specific partner
        return bookingService.getAllBookings().stream()
                .filter(booking -> booking.getPartner() != null && 
                       booking.getPartner().getId().equals(partnerId))
                .toList();
    }
    
    @GetMapping("/user/{userId}")
    public List<Booking> getUserBookings(@PathVariable Long userId) {
        // This endpoint can be used to get bookings for a specific user
        return bookingService.getAllBookings().stream()
                .filter(booking -> booking.getUser() != null && 
                       booking.getUser().getId().equals(userId))
                .toList();
    }
    
    @PostMapping("/{id}/accept")
    public Booking acceptBooking(@PathVariable Long id) {
        return bookingService.acceptBooking(id);
    }
    
    @PostMapping("/{id}/rate")
    public Booking rateBooking(@PathVariable Long id, @RequestParam int rating, @RequestParam(required = false) String note) {
        return bookingService.rateBooking(id, rating, note);
    }
    
    @DeleteMapping("/user/{userId}/clear-history")
    public String clearUserBookingHistory(@PathVariable Long userId) {
        bookingService.clearUserBookingHistory(userId);
        return "Booking history cleared successfully";
    }
}
