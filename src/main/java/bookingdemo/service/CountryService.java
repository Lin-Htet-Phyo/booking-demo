package bookingdemo.service;

import bookingdemo.dto.CountryDto;
import bookingdemo.entity.Country;
import bookingdemo.entity.User;
import bookingdemo.exception.CountryNotFoundException;
import bookingdemo.repository.CountryRepository;
import bookingdemo.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Date;
import java.util.List;

@Service
@RequestMapping(path = "/api/auth")
public class CountryService {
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
    public CountryDto create(CountryDto dto) {
        Country country = new Country();
        country.setName(dto.getName());
        country.setCode(dto.getCode());
        country.setCreatedBy(getCurrentUsername());
        country.setUpdatedBy(getCurrentUsername());
        country.setCreatedAt(new Date());
        country.setUpdatedAt(new Date());
        return new CountryDto(countryRepository.save(country));
    }

    @Transactional
    public CountryDto update(CountryDto dto) {
        Country country = countryRepository.findById(dto.getId())
                .orElseThrow(() -> new CountryNotFoundException(dto.getId()));
        country.setName(dto.getName());
        country.setCode(dto.getCode());
        country.setUpdatedBy(getCurrentUsername());
        country.setUpdatedAt(new Date());
        return new CountryDto(countryRepository.save(country));
    }

    public CountryDto getById(Long id) {
        return new CountryDto(countryRepository.findById(id)
                .orElseThrow(() -> new CountryNotFoundException(id)));
    }

    public List<CountryDto> getAll() {
        return countryRepository.findAll().stream().map(CountryDto::new).toList();
    }

    @Transactional
    public void delete(Long id) {
        Country country = countryRepository.findById(id)
                .orElseThrow(() -> new CountryNotFoundException(id));
        countryRepository.delete(country);
    }
}
