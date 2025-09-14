package bookingdemo.service;

import bookingdemo.dto.UserPackageDto;
import bookingdemo.entity.Package;
import bookingdemo.entity.User;
import bookingdemo.entity.UserPackage;
import bookingdemo.repository.PackageRepository;
import bookingdemo.repository.UserPackageRepository;
import bookingdemo.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class UserPackageService {
    @Autowired
    private PackageRepository packageRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private UserPackageRepository userPackageRepository;
    @Autowired
    private PaymentService paymentService;

    @Transactional
    public UserPackageDto purchasePackage(Long packageId, String email, String cardInfo) throws Exception {
        User user = Optional.ofNullable(userRepository.findUserByEmail(email))
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        Package pkg = packageRepository.findById(packageId)
                .orElseThrow(() -> new EntityNotFoundException("Package not found"));

        boolean cardValid = paymentService.addPaymentCard(cardInfo);
        if (!cardValid) {
            throw new Exception("Invalid payment card");
        }

        boolean paid = paymentService.paymentCharge(user.getId().toString(), pkg.getPrice());
        if (!paid) {
            throw new Exception("Payment failed");
        }

        UserPackage userPackage = new UserPackage();
        userPackage.setUser(user);
        userPackage.setAPackage(pkg);
        userPackage.setRemainingCredits(pkg.getCredits());
        userPackage.setPurchaseDate(new Date());

        LocalDateTime expiry = LocalDateTime.now().plusDays(pkg.getDurationDays());
        userPackage.setExpiryDate(Date.from(expiry.atZone(ZoneId.systemDefault()).toInstant()));

        return new UserPackageDto(userPackageRepository.save(userPackage));
    }

    public List<UserPackage> getActivePackages(String email) {
        return userPackageRepository.findByUser_EmailAndExpiredFalse(email);
    }

}
