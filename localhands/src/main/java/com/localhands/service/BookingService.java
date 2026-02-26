package com.localhands.service;

import com.localhands.model.Booking;
import com.localhands.model.BookingStatus;
import com.localhands.model.Partner;
import com.localhands.model.User;
import com.localhands.repository.BookingRepository;
import com.localhands.repository.PartnerRepository;
import com.localhands.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingService {
    @Autowired
    private BookingRepository bookingRepository;
    @Autowired
    private PartnerRepository partnerRepository;
    @Autowired
    private UserRepository userRepository;

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    public Booking saveBooking(Booking booking) {
        System.out.println("=== BOOKING SERVICE DEBUG ===");
        
        // Fetch full User and Partner entities
        if (booking.getUser() != null && booking.getUser().getId() != null) {
            User user = userRepository.findById(booking.getUser().getId()).orElse(null);
            if (user == null) {
                throw new IllegalArgumentException("User not found with ID: " + booking.getUser().getId());
            }
            booking.setUser(user);
            System.out.println("User found: " + user.getName());
        } else {
            throw new IllegalArgumentException("User is required");
        }
        
        if (booking.getPartner() != null && booking.getPartner().getId() != null) {
            Partner partner = partnerRepository.findById(booking.getPartner().getId()).orElse(null);
            if (partner == null) {
                throw new IllegalArgumentException("Partner not found with ID: " + booking.getPartner().getId());
            }
            if (!partner.isAvailable()) {
                throw new IllegalArgumentException("Partner is not available");
            }
            booking.setPartner(partner);
            System.out.println("Partner found: " + partner.getName());
        } else {
            throw new IllegalArgumentException("Partner is required");
        }
        
        // Check if partner has auto-accept enabled
        Partner partner = booking.getPartner();
        if (partner.isAutoAcceptBookings()) {
            // Auto-accept the booking
            booking.setStatus(BookingStatus.CONFIRMED);
            System.out.println("Booking auto-accepted for partner: " + partner.getName());
        } else {
            // Set initial status as PENDING for partner review
            booking.setStatus(BookingStatus.PENDING);
        }
        
        booking.setOtp(generateOtp());
        
        // If no estimated hours provided, set default to 1 hour
        if (booking.getEstimatedHours() <= 0) {
            booking.setEstimatedHours(1.0);
        }
        
        booking.calculateTotalAmount();
        
        System.out.println("Booking details:");
        System.out.println("- Status: " + booking.getStatus());
        System.out.println("- Service Type: " + booking.getServiceType());
        System.out.println("- Estimated Hours: " + booking.getEstimatedHours());
        System.out.println("- OTP: " + booking.getOtp());
        System.out.println("- Total Amount: " + booking.getTotalAmount());
        
        // Mark partner as busy during confirmed booking
        partner.setAvailable(false);
        partnerRepository.save(partner);
        System.out.println("Partner marked as unavailable: " + partner.getName());
        
        Booking savedBooking = bookingRepository.save(booking);
        System.out.println("Booking saved with ID: " + savedBooking.getId());
        System.out.println("=== END BOOKING SERVICE DEBUG ===");
        
        return savedBooking;
    }

    public Booking startWork(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId).orElseThrow(
            () -> new IllegalArgumentException("Booking not found")
        );
        
        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new IllegalStateException("Booking must be confirmed to start work");
        }
        
        booking.setActualStartTime(LocalDateTime.now());
        booking.setStatus(BookingStatus.IN_PROGRESS);
        
        System.out.println("Work started for booking ID: " + bookingId + " at " + booking.getActualStartTime());
        
        return bookingRepository.save(booking);
    }

    public Booking completeBooking(Long bookingId, String otp) {
        Booking booking = bookingRepository.findById(bookingId).orElseThrow();
        if (!booking.getOtp().equals(otp)) {
            throw new IllegalArgumentException("Invalid OTP");
        }
        
        // Set actual end time and calculate worked hours
        if (booking.getActualStartTime() == null) {
            // If work wasn't formally started, assume it started at booking time
            booking.setActualStartTime(booking.getStartTime());
        }
        
        booking.setActualEndTime(LocalDateTime.now());
        booking.calculateWorkedHours();
        booking.calculateTotalAmount(); // Recalculate based on actual hours
        booking.setStatus(BookingStatus.COMPLETED);
        booking.setCompleted(true);
        
        // Mark partner available again
        Partner partner = booking.getPartner();
        partner.setAvailable(true);
        partnerRepository.save(partner);
        
        System.out.println("Booking completed - Worked hours: " + booking.getWorkedHours() + 
                         ", Final amount: ₹" + booking.getTotalAmount());
        
        return bookingRepository.save(booking);
    }

    public Booking acceptBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId).orElseThrow(
            () -> new IllegalArgumentException("Booking not found")
        );
        
        if (booking.getStatus() != BookingStatus.PENDING && booking.getStatus() != BookingStatus.PARTNER_REVIEW) {
            throw new IllegalStateException("Booking cannot be accepted in current status: " + booking.getStatus());
        }
        
        booking.setStatus(BookingStatus.CONFIRMED);
        System.out.println("Booking " + bookingId + " accepted by partner");
        
        return bookingRepository.save(booking);
    }
    
    public Booking rateBooking(Long bookingId, int rating, String note) {
        Booking booking = bookingRepository.findById(bookingId).orElseThrow(
            () -> new IllegalArgumentException("Booking not found")
        );
        
        if (booking.getStatus() != BookingStatus.COMPLETED) {
            throw new IllegalStateException("Booking must be completed before rating");
        }
        
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }
        
        booking.setRating(rating);
        booking.setCustomerNote(note);
        booking.setStatus(BookingStatus.RATED);
        
        // Update partner's average rating
        Partner partner = booking.getPartner();
        updatePartnerRating(partner, rating);
        
        System.out.println("Booking " + bookingId + " rated: " + rating + " stars");
        System.out.println("Partner " + partner.getName() + " new average rating: " + partner.getAverageRating() + " (" + partner.getTotalRatings() + " ratings)");
        
        return bookingRepository.save(booking);
    }
    
    private void updatePartnerRating(Partner partner, int newRating) {
        int totalRatings = partner.getTotalRatings();
        double currentAverage = partner.getAverageRating();
        
        // Calculate new average rating
        double newAverage = ((currentAverage * totalRatings) + newRating) / (totalRatings + 1);
        
        partner.setAverageRating(Math.round(newAverage * 10.0) / 10.0); // Round to 1 decimal place
        partner.setTotalRatings(totalRatings + 1);
        
        partnerRepository.save(partner);
    }
    
    public void clearUserBookingHistory(Long userId) {
        List<Booking> userBookings = bookingRepository.findAll().stream()
                .filter(booking -> booking.getUser() != null && 
                       booking.getUser().getId().equals(userId) &&
                       (booking.getStatus() == BookingStatus.COMPLETED || 
                        booking.getStatus() == BookingStatus.RATED ||
                        booking.getStatus() == BookingStatus.CANCELLED))
                .toList();
        
        bookingRepository.deleteAll(userBookings);
        System.out.println("Cleared " + userBookings.size() + " completed bookings for user " + userId);
    }

    private String generateOtp() {
        return String.valueOf(100000 + (int)(Math.random() * 900000));
    }
}
