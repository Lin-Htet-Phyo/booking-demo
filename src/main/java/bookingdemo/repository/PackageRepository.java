package bookingdemo.repository;

import bookingdemo.entity.Package;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface PackageRepository extends JpaRepository<Package, Long> {

    List<Package> findByCountry_Code(String countryCode);
}
