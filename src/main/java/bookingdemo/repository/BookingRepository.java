package bookingdemo.repository;

import bookingdemo.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Date;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    @Query("SELECT CASE WHEN COUNT(b) > 0 THEN true ELSE false END FROM Booking b " +
            "WHERE b.user.id = :userId AND b.status = 'BOOKED' " +
            "AND b.classSchedule.startTime < :endTime " +
            "AND b.classSchedule.endTime > :startTime")
    boolean hasOverlapBooking(Long userId, Date startTime, Date endTime);
}
