package bookingdemo.exception;

public class PackageNotFoundException extends RuntimeException {
    public PackageNotFoundException(Long id) {
        super("Package not found: " + id);
    }
}
