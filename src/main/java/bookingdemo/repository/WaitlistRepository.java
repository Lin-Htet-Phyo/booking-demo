package bookingdemo.repository;

import bookingdemo.entity.ClassSchedule;
import bookingdemo.entity.Waitlist;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WaitlistRepository extends JpaRepository<Waitlist, Long> {
    List<Waitlist> findByClassSchedule(ClassSchedule classSchedule);

    Optional<Waitlist> findFirstByClassScheduleOrderByJoinedAtAsc(ClassSchedule classSchedule);
}
