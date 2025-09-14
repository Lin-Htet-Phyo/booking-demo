package bookingdemo.repository;

import bookingdemo.entity.ClassSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

public interface ClassScheduleRepository extends JpaRepository<ClassSchedule, Long> {
    List<ClassSchedule> findClassScheduleByCountry_Code(String code);

    List<ClassSchedule> findByEndTimeBefore(Date now);

    Optional<ClassSchedule> findByIdAndActiveTrue(Long id);
}
