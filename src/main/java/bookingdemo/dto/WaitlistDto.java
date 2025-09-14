package bookingdemo.dto;

import bookingdemo.entity.Waitlist;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class WaitlistDto {
    private Long id;
    @NotNull(message = "User ID is required")
    private Long userId;
    @NotNull(message = "ClassSchedule ID is required")
    private Long classScheduleId;
    private LocalDateTime joinedAt;

    public WaitlistDto(Waitlist waitlist) {
        this.id = waitlist.getId();
        this.userId = waitlist.getUser() != null ? waitlist.getUser().getId() : null;
        this.classScheduleId = waitlist.getClassSchedule() != null ? waitlist.getClassSchedule().getId() : null;
        this.joinedAt = waitlist.getJoinedAt();
    }
}
