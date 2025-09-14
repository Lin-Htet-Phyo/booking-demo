package bookingdemo.dto;

import bookingdemo.entity.Package;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PackageDto {
    private Long id;
    @NotBlank(message = "Package name cannot be blank")
    private String name;
    @NotNull(message = "Credits cannot be null")
    @Min(value = 1, message = "Credits must be at least 1")
    private int credits;
    @NotNull(message = "Price cannot be null")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    private Double price;
    @NotNull(message = "Duration cannot be null")
    @Min(value = 1, message = "Duration must be at least 1 day")
    private int durationDays;
    private boolean available;
    private String createdBy;
    private String updatedBy;
    private Long createdAt;
    private Long updatedAt;
    @NotNull(message = "Country ID cannot be null")
    private Long countryId;

    public PackageDto(Package pack) {
        this.id = pack.getId();
        this.name = pack.getName();
        this.credits = pack.getCredits();
        this.price = pack.getPrice();
        this.durationDays = pack.getDurationDays();
        this.available = pack.isAvailable();
        this.createdBy = pack.getCreatedBy();
        this.updatedBy = pack.getUpdatedBy();
        this.createdAt = pack.getCreatedAt() != null ? pack.getCreatedAt().getTime() : null;
        this.updatedAt = pack.getUpdatedAt() != null ? pack.getUpdatedAt().getTime() : null;
        this.countryId = pack.getCountry() != null ? pack.getCountry().getId() : null;
    }
}
