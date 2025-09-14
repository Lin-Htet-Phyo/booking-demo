package bookingdemo.controller;

import bookingdemo.dto.ClassScheduleDto;
import bookingdemo.entity.ClassSchedule;
import bookingdemo.service.ClassScheduleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Class Schedule", description = "APIs for managing class schedules")
public class ClassScheduleController {
    @Autowired
    private ClassScheduleService classScheduleService;

    @Operation(summary = "Register a new class schedule (Admin only)")
    @PostMapping("/admin/schedule")
    public ResponseEntity<ClassScheduleDto> register(@Valid @RequestBody ClassScheduleDto dto) {
        return ResponseEntity.ok(classScheduleService.register(dto));
    }

    @Operation(summary = "Update a class schedule (Admin only)")
    @PutMapping("/admin/schedule/{id}")
    public ResponseEntity<ClassScheduleDto> update(@PathVariable Long id, @Valid @RequestBody ClassScheduleDto dto) {
        dto.setId(id);
        return ResponseEntity.ok(classScheduleService.update(dto));
    }

    @Operation(summary = "Delete a class schedule (Admin only)")
    @DeleteMapping("/admin/schedule/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        classScheduleService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get available schedules by country")
    @GetMapping("/schedule/country/{countryCode}")
    public ResponseEntity<List<ClassSchedule>> findByCountry(@PathVariable String countryCode) {
        return ResponseEntity.ok(classScheduleService.findAllAvailableByCountry(countryCode));
    }
}
