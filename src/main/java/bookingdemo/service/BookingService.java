package bookingdemo.service;

import bookingdemo.dto.BookingDto;
import bookingdemo.entity.Booking;
import bookingdemo.entity.ClassSchedule;
import bookingdemo.entity.UserPackage;
import bookingdemo.entity.Waitlist;
import bookingdemo.exception.*;
import bookingdemo.repository.BookingRepository;
import bookingdemo.repository.ClassScheduleRepository;
import bookingdemo.repository.UserPackageRepository;
import bookingdemo.repository.WaitlistRepository;
import bookingdemo.status.BookingStatus;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class BookingService {
    @Autowired
    private BookingRepository bookingRepository;
    @Autowired
    private ClassScheduleRepository classScheduleRepository;
    @Autowired
    private UserPackageRepository userPackageRepository;
    @Autowired
    private WaitlistRepository waitlistRepository;

    @Autowired
    private StringRedisTemplate redisTemplate;

    private static final String CLASS_LOCK_PREFIX = "class_lock:";


    @Transactional
    public BookingDto bookClass(Long userId, Long classId) throws Exception {
        String lockKey = CLASS_LOCK_PREFIX + classId;
        ValueOperations<String, String> ops = redisTemplate.opsForValue();

        if (!ops.setIfAbsent(lockKey, "LOCK", java.time.Duration.ofSeconds(5))) {
            throw new ClassFullException("Class is being booked by others, try again.");
        }

        try {
            // Only fetch active schedules
            ClassSchedule schedule = classScheduleRepository.findByIdAndActiveTrue(classId)
                    .orElseThrow(() -> new ClassScheduleNotFoundException(classId));

            boolean overlap = bookingRepository.hasOverlapBooking(userId, schedule.getStartTime(), schedule.getEndTime());
            if (overlap) {
                throw new BookingOverlapException("You already have a booking in this time range.");
            }

            List<UserPackage> activePackages = userPackageRepository
                    .findByUserIdAndExpiredFalseAndExpiryDateAfterOrderByExpiryDateAsc(
                            userId, new Date()
                    );

            if (activePackages.isEmpty()) {
                throw new UserPackageNotFoundException("No active packages with credits");
            }

            UserPackage userPackage = useCreditsForClass(userId, schedule.getRequiredCredits());

            // Expiry check (date-based)
            if (userPackage.getExpiryDate().before(new Date())) {
                userPackage.setExpired(true);
                userPackageRepository.save(userPackage);
                throw new UserPackageNotFoundException("Package already expired");
            }


            Booking booking = new Booking();
            booking.setUser(userPackage.getUser());
            booking.setClassSchedule(schedule);
            booking.setUserPackage(userPackage);
            booking.setBookingTime(new Date());

            if (schedule.getBookedCount() < schedule.getCapacity()) {
                // Normal booking
                schedule.setBookedCount(schedule.getBookedCount() + 1);
                booking.setStatus(BookingStatus.BOOKED);
                classScheduleRepository.save(schedule);
                userPackageRepository.save(userPackage);
            } else {
                // Add to waitlist
                Waitlist waitlist = new Waitlist();
                waitlist.setUser(userPackage.getUser());
                waitlist.setClassSchedule(schedule);
                waitlist.setJoinedAt(LocalDateTime.now());
                waitlistRepository.save(waitlist);
                booking.setStatus(BookingStatus.WAITLISTED);
            }
            return new BookingDto(bookingRepository.save(booking));
        } finally {
            redisTemplate.delete(lockKey);
        }
    }

    @Transactional
    public void cancelBooking(Long bookingId) throws Exception {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new Exception("Booking not found"));

        ClassSchedule schedule = booking.getClassSchedule();
        UserPackage userPackage = booking.getUserPackage();
        booking.setCancelTime(new Date());

        LocalDateTime start = schedule.getStartTime().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
        LocalDateTime now = LocalDateTime.now();

        if (booking.getStatus() == BookingStatus.BOOKED && now.isBefore(start.minusHours(4))) {
            userPackage.setRemainingCredits(userPackage.getRemainingCredits() + schedule.getRequiredCredits());
            userPackageRepository.save(userPackage);

            schedule.setBookedCount(schedule.getBookedCount() - 1);

            Optional<Waitlist> firstWait = waitlistRepository.findFirstByClassScheduleOrderByJoinedAtAsc(schedule);
            if (firstWait.isPresent()) {
                Waitlist w = firstWait.get();
                waitlistRepository.delete(w);

                UserPackage wp = userPackageRepository.findActiveByUserId(w.getUser().getId(), new Date())
                        .orElseThrow(() -> new Exception("Waitlist user has no active package"));

                if (wp.getRemainingCredits() >= schedule.getRequiredCredits()) {
                    wp.setRemainingCredits(wp.getRemainingCredits() - schedule.getRequiredCredits());
                    userPackageRepository.save(wp);

                    Booking promoted = new Booking();
                    promoted.setUser(w.getUser());
                    promoted.setClassSchedule(schedule);
                    promoted.setUserPackage(wp);
                    promoted.setBookingTime(new Date());
                    promoted.setStatus(BookingStatus.BOOKED);
                    bookingRepository.save(promoted);

                    schedule.setBookedCount(schedule.getBookedCount() + 1);
                }
            }
        }

        booking.setStatus(BookingStatus.CANCELED);

        classScheduleRepository.save(schedule);
        bookingRepository.save(booking);
    }

    @Transactional
    public void refundWaitlistUsers(Long classId) throws Exception {
        ClassSchedule schedule = classScheduleRepository.findById(classId)
                .orElseThrow(() -> new ClassScheduleNotFoundException(classId));

        List<Waitlist> waitlists = waitlistRepository.findByClassSchedule(schedule);
        for (Waitlist w : waitlists) {
            UserPackage wp = userPackageRepository.findActiveByUserId(w.getUser().getId(), new Date())
                    .orElseThrow(() -> new Exception("No active package for waitlist refund"));

            wp.setRemainingCredits(wp.getRemainingCredits() + schedule.getRequiredCredits());
            userPackageRepository.save(wp);
            waitlistRepository.delete(w);
        }
    }

    @Transactional
    public BookingDto checkIn(Long bookingId) throws Exception {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingException("Booking not found"));

        if (booking.getStatus() != BookingStatus.BOOKED) {
            throw new Exception("Only booked users can check in");
        }

        booking.setStatus(BookingStatus.CHECKED_IN);
        return new BookingDto(bookingRepository.save(booking));
    }

    public UserPackage useCreditsForClass(Long userId, int requiredCredits) {
        List<UserPackage> activePackages = userPackageRepository
                .findByUserIdAndExpiredFalseAndExpiryDateAfterOrderByExpiryDateAsc(
                        userId, new Date()
                );

        if (activePackages.isEmpty()) {
            throw new UserPackageNotFoundException("No active packages with credits");
        }

        for (UserPackage userPackage : activePackages) {
            if (userPackage.getRemainingCredits() >= requiredCredits) {
                userPackage.setRemainingCredits(userPackage.getRemainingCredits() - requiredCredits);

                // expire package if credits become 0
                if (userPackage.getRemainingCredits() == 0) {
                    userPackage.setExpired(true);
                }

                return userPackageRepository.save(userPackage);
            }
        }

        throw new UserPackageNotFoundException("Not enough credits in any active package");
    }

}
