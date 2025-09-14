package bookingdemo.dto;

import bookingdemo.entity.Booking;
import bookingdemo.status.BookingStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class BookingDto {
    private Long id;
    @NotNull(message = "User ID is required")
    private Long userId;
    @NotNull(message = "ClassSchedule ID is required")
    private Long classScheduleId;
    @NotNull(message = "UserPackage ID is required")
    private Long userPackageId;
    private BookingStatus status;
    private Long bookingTime;
    private Long cancelTime;

    public BookingDto(Booking booking) {
        this.id = booking.getId();
        this.userId = booking.getUser() != null ? booking.getUser().getId() : null;
        this.classScheduleId = booking.getClassSchedule() != null ? booking.getClassSchedule().getId() : null;
        this.userPackageId = booking.getUserPackage() != null ? booking.getUserPackage().getId() : null;
        this.status = booking.getStatus();
        this.bookingTime = booking.getBookingTime() != null ? booking.getBookingTime().getTime() : null;
        this.cancelTime = booking.getCancelTime() != null ? booking.getCancelTime().getTime() : null;
    }
}
