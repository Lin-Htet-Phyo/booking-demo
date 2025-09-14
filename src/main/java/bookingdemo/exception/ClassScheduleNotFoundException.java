package bookingdemo.exception;

public class ClassScheduleNotFoundException extends RuntimeException {
    public ClassScheduleNotFoundException(Long id) {
        super("Class schedule not found: " + id);
    }
}
