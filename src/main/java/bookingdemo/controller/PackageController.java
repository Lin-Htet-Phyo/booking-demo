package bookingdemo.controller;

import bookingdemo.dto.PackageDto;
import bookingdemo.service.PackageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Package", description = "APIs for managing packages")
public class PackageController {
    @Autowired
    private PackageService packageService;

    @Operation(summary = "Create a new package (Admin only)")
    @PostMapping("/admin/package")
    public ResponseEntity<PackageDto> create(@Valid @RequestBody PackageDto dto) {
        return ResponseEntity.ok(packageService.create(dto));
    }

    @Operation(summary = "Update a package (Admin only)")
    @PutMapping("/admin/package/{id}")
    public ResponseEntity<PackageDto> update(@PathVariable Long id, @Valid @RequestBody PackageDto dto) {
        dto.setId(id);
        return ResponseEntity.ok(packageService.update(dto));
    }

    @Operation(summary = "Get package by ID")
    @GetMapping("/package/{id}")
    public ResponseEntity<PackageDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(packageService.getById(id));
    }

    @Operation(summary = "Get packages by country")
    @GetMapping("/package/country/{countryCode}")
    public ResponseEntity<List<PackageDto>> getByCountry(@PathVariable String countryCode) {
        return ResponseEntity.ok(packageService.getByCountry(countryCode));
    }

    @Operation(summary = "Delete package by ID (Admin only)")
    @DeleteMapping("/admin/package/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        packageService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
