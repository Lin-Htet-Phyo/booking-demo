package bookingdemo.controller;

import bookingdemo.dto.BookingDto;
import bookingdemo.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bookings")
@Tag(name = "Bookings", description = "APIs for booking and managing classes")
public class BookingController {
    @Autowired
    private BookingService bookingService;

    @Operation(summary = "Book a class")
    @PostMapping
    public ResponseEntity<BookingDto> bookClass(
            @RequestParam Long userId,
            @RequestParam Long classId) throws Exception {
        return ResponseEntity.ok(bookingService.bookClass(userId, classId));
    }

    @Operation(summary = "Cancel booking by ID")
    @PostMapping("/{id}/cancel")
    public ResponseEntity<Void> cancelBooking(@PathVariable Long id) throws Exception {
        bookingService.cancelBooking(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Check-in for booked class")
    @PostMapping("/{id}/check-in")
    public ResponseEntity<BookingDto> checkIn(@PathVariable Long id) throws Exception {
        return ResponseEntity.ok(bookingService.checkIn(id));
    }

    @Operation(summary = "Refund waitlist users for a class")
    @PostMapping("/refund-waitlist/{classId}")
    public ResponseEntity<Void> refundWaitlist(@PathVariable Long classId) throws Exception {
        bookingService.refundWaitlistUsers(classId);
        return ResponseEntity.noContent().build();
    }
}
