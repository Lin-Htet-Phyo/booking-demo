package bookingdemo.dto;

import bookingdemo.entity.ClassSchedule;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ClassScheduleDto {
    private Long id;
    @NotBlank(message = "Class name cannot be blank")
    private String className;
    @NotNull(message = "Country ID is required")
    private Long countryId;
    @Min(value = 1, message = "Required credits must be at least 1")
    private int requiredCredits;
    @Min(value = 1, message = "Capacity must be at least 1")
    private int capacity;
    private Integer bookedCount;
    private String createdBy;
    private String updatedBy;
    @NotNull(message = "Start time is required")
    private Long startTime;
    @NotNull(message = "End time is required")
    private Long endTime;
    private boolean active;

    public ClassScheduleDto(ClassSchedule schedule) {
        this.id = schedule.getId();
        this.className = schedule.getClassName();
        this.countryId = schedule.getCountry() != null ? schedule.getCountry().getId() : null;
        this.requiredCredits = schedule.getRequiredCredits();
        this.capacity = schedule.getCapacity();
        this.bookedCount = schedule.getBookedCount();
        this.startTime = schedule.getStartTime() != null ? schedule.getStartTime().getTime() : null;
        this.endTime = schedule.getEndTime() != null ? schedule.getEndTime().getTime() : null;
        this.active = schedule.isActive();
    }
}
