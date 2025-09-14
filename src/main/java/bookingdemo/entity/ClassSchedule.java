package bookingdemo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class ClassSchedule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String className;
    private int requiredCredits;
    private int capacity;
    private int bookedCount = 0;
    private boolean active = true;

    private Date startTime;
    private Date endTime;

    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private Country country;

    private String createdBy;
    private String updatedBy;
}
