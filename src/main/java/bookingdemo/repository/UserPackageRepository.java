package bookingdemo.repository;

import bookingdemo.entity.UserPackage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Optional;

public interface UserPackageRepository extends JpaRepository<UserPackage, Long> {
    List<UserPackage> findByUser_EmailAndExpiredFalse(String email);

    @Query("SELECT up FROM UserPackage up " +
            "WHERE up.user.id = :userId AND up.expired = false AND up.expiryDate > :date " +
            "ORDER BY up.expiryDate ASC")
    Optional<UserPackage> findActiveByUserId(@Param("userId") Long userId,
                                             @Param("date") Date date);

    List<UserPackage> findByUserIdAndExpiredFalseAndExpiryDateAfterOrderByExpiryDateAsc(
            Long userId, Date now
    );
}
