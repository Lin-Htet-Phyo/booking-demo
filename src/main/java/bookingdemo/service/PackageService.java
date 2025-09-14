package bookingdemo.service;

import bookingdemo.dto.PackageDto;
import bookingdemo.entity.Country;
import bookingdemo.entity.Package;
import bookingdemo.entity.User;
import bookingdemo.exception.CountryNotFoundException;
import bookingdemo.exception.PackageNotFoundException;
import bookingdemo.repository.CountryRepository;
import bookingdemo.repository.PackageRepository;
import bookingdemo.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class PackageService {
    @Autowired
    private PackageRepository packageRepository;
    @Autowired
    private CountryRepository countryRepository;
    @Autowired
    private UserRepository userRepository;

    private String getCurrentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User user = this.userRepository.findUserByEmail(auth.getName());
        return user.getName();
    }

    @Transactional
    public PackageDto create(PackageDto dto) {
        Country country = countryRepository.findById(dto.getCountryId())
                .orElseThrow(() -> new CountryNotFoundException(dto.getCountryId()));

        bookingdemo.entity.Package pack = new Package();
        pack.setName(dto.getName());
        pack.setCountry(country);
        pack.setCredits(dto.getCredits());
        pack.setPrice(dto.getPrice());
        pack.setDurationDays(dto.getDurationDays());
        pack.setCreatedBy(getCurrentUsername());
        pack.setUpdatedBy(getCurrentUsername());
        pack.setUpdatedAt(new Date());
        pack.setCreatedAt(new Date());

        return new PackageDto(packageRepository.save(pack));
    }

    @Transactional
    public PackageDto update(PackageDto dto) {
        Package pack = packageRepository.findById(dto.getId())
                .orElseThrow(() -> new PackageNotFoundException(dto.getId()));

        Country country = countryRepository.findById(dto.getCountryId())
                .orElseThrow(() -> new CountryNotFoundException(dto.getCountryId()));

        pack.setName(dto.getName());
        pack.setCountry(country);
        pack.setCredits(dto.getCredits());
        pack.setPrice(dto.getPrice());
        pack.setDurationDays(dto.getDurationDays());
        pack.setUpdatedBy(getCurrentUsername());
        pack.setUpdatedAt(new Date());

        return new PackageDto(packageRepository.save(pack));
    }

    public PackageDto getById(Long id) {
        return new PackageDto(packageRepository.findById(id)
                .orElseThrow(() -> new PackageNotFoundException(id)));
    }

    public List<PackageDto> getByCountry(String countryCode) {
        return packageRepository.findByCountry_Code(countryCode)
                .stream().map(PackageDto::new).toList();
    }

    @Transactional
    public void delete(Long id) {
        Package pack = packageRepository.findById(id)
                .orElseThrow(() -> new PackageNotFoundException(id));
        packageRepository.delete(pack);
    }
}
