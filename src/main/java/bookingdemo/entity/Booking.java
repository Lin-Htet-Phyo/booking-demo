package bookingdemo.entity;

import bookingdemo.status.BookingStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private User user;

    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private ClassSchedule classSchedule;

    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private UserPackage userPackage;

    private Date bookingTime;
    private Date cancelTime;

    @Enumerated(EnumType.STRING)
    private BookingStatus status;
}
