package bookingdemo.exception;

public class UserPackageNotFoundException extends RuntimeException {
    public UserPackageNotFoundException(String message) {
        super(message);
    }
}
