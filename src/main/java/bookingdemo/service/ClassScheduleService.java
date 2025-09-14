package bookingdemo.service;

import bookingdemo.dto.ClassScheduleDto;
import bookingdemo.entity.ClassSchedule;
import bookingdemo.entity.Country;
import bookingdemo.entity.User;
import bookingdemo.exception.ClassScheduleNotFoundException;
import bookingdemo.exception.CountryNotFoundException;
import bookingdemo.repository.ClassScheduleRepository;
import bookingdemo.repository.CountryRepository;
import bookingdemo.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Date;
import java.util.List;

@Service
public class ClassScheduleService {
    @Autowired
    private ClassScheduleRepository classScheduleRepository;

    @Autowired
    private CountryRepository countryRepository;

    @Autowired
    private UserRepository userRepository;

    private String getCurrentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User user = this.userRepository.findUserByEmail(auth.getName());
        return user.getName();
    }

    private Country getCountryOrThrow(Long countryId) {
        return countryRepository.findById(countryId)
                .orElseThrow(() -> new CountryNotFoundException(countryId));
    }

    private ClassSchedule getClassScheduleOrThrow(Long id) {
        return classScheduleRepository.findById(id)
                .orElseThrow(() -> new ClassScheduleNotFoundException(id));
    }

    @Transactional
    @CacheEvict(value = "classSchedules", allEntries = true)
    public ClassScheduleDto register(ClassScheduleDto dto) {
        ClassSchedule schedule = new ClassSchedule();
        mapDtoToEntity(dto, schedule);
        schedule.setCreatedBy(getCurrentUsername());
        schedule.setUpdatedBy(getCurrentUsername());
        return new ClassScheduleDto(classScheduleRepository.save(schedule));
    }

    @Transactional
    @CacheEvict(value = "classSchedules", allEntries = true)
    public ClassScheduleDto update(ClassScheduleDto dto) {
        ClassSchedule schedule = getClassScheduleOrThrow(dto.getId());
        mapDtoToEntity(dto, schedule);
        schedule.setUpdatedBy(getCurrentUsername());
        return new ClassScheduleDto(classScheduleRepository.save(schedule));
    }

    @Transactional
    @CacheEvict(value = "classSchedules", allEntries = true)
    public void delete(Long id) {
        ClassSchedule schedule = getClassScheduleOrThrow(id);
        classScheduleRepository.delete(schedule);
    }

    @Cacheable(value = "classSchedules", key = "#countryCode")
    public List<ClassSchedule> findAllAvailableByCountry(String countryCode) {
        return classScheduleRepository.findClassScheduleByCountry_Code(countryCode);
    }

    @Scheduled(cron = "0 0 0 * * ?")
    @Transactional
    public void expirePastSchedules() {
        Date now = Date.from(Instant.now());
        List<ClassSchedule> expired = classScheduleRepository.findByEndTimeBefore(now);
        for (ClassSchedule cs : expired) {
            cs.setActive(false);
            classScheduleRepository.save(cs);
        }
    }

    private void mapDtoToEntity(ClassScheduleDto dto, ClassSchedule entity) {
        entity.setClassName(dto.getClassName());
        entity.setCapacity(dto.getCapacity());
        entity.setBookedCount(dto.getBookedCount() != null ? dto.getBookedCount() : 0);
        entity.setRequiredCredits(dto.getRequiredCredits());
        entity.setCountry(getCountryOrThrow(dto.getCountryId()));
        entity.setStartTime(new Date(dto.getStartTime()));
        entity.setEndTime(new Date(dto.getEndTime()));
        entity.setActive(dto.isActive());
    }
}
