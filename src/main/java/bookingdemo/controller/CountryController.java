package bookingdemo.controller;

import bookingdemo.dto.CountryDto;
import bookingdemo.service.CountryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(path = "/api/admin")
@Tag(name = "Country", description = "APIs for managing countries (Admin only)")
public class CountryController {
    @Autowired
    private CountryService countryService;

    @Operation(summary = "Create a new country")
    @PostMapping("/country")
    public ResponseEntity<CountryDto> create(@Valid @RequestBody CountryDto dto) {
        return ResponseEntity.ok(countryService.create(dto));
    }

    @Operation(summary = "Update a country by ID")
    @PutMapping("/country/{id}")
    public ResponseEntity<CountryDto> update(@PathVariable Long id, @Valid @RequestBody CountryDto dto) {
        dto.setId(id);
        return ResponseEntity.ok(countryService.update(dto));
    }

    @Operation(summary = "Get country by ID")
    @GetMapping("/country/{id}")
    public ResponseEntity<CountryDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(countryService.getById(id));
    }

    @Operation(summary = "Get all countries")
    @GetMapping("/countries")
    public ResponseEntity<List<CountryDto>> getAll() {
        return ResponseEntity.ok(countryService.getAll());
    }

    @Operation(summary = "Delete a country by ID")
    @DeleteMapping("/country/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        countryService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
