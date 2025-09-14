package bookingdemo.controller;

import bookingdemo.dto.UserPackageDto;
import bookingdemo.entity.UserPackage;
import bookingdemo.service.UserPackageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user-package")
@Tag(name = "User Package", description = "APIs for purchasing and managing user packages")
public class UserPackageController {
    @Autowired
    private UserPackageService userPackageService;

    @Operation(summary = "Purchase a package for a user")
    @PostMapping("/purchase")
    public ResponseEntity<UserPackageDto> purchasePackage(
            @RequestParam @NotNull Long packageId,
            @RequestParam @NotBlank String email,
            @RequestParam @NotBlank String cardInfo) throws Exception {
        return ResponseEntity.ok(userPackageService.purchasePackage(packageId, email, cardInfo));
    }

    @Operation(summary = "Get active packages for a user")
    @GetMapping
    public ResponseEntity<List<UserPackage>> getActive(@RequestParam String email) {
        return ResponseEntity.ok(userPackageService.getActivePackages(email));
    }
}
