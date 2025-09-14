package bookingdemo.dto;

import bookingdemo.entity.UserPackage;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UserPackageDto {
    private Long id;
    @NotNull(message = "User ID is required")
    private Long userId;
    @NotNull(message = "Package ID is required")
    private Long packageId;
    @Min(value = 0, message = "Remaining credits cannot be negative")
    private int remainingCredits;
    @NotNull(message = "Purchase date is required")
    private Long purchaseDate;
    @NotNull(message = "Expiry date is required")
    private Long expiryDate;
    private boolean expired;

    public UserPackageDto(UserPackage userPackage) {
        this.id = userPackage.getId();
        this.userId = userPackage.getUser().getId();
        this.packageId = userPackage.getAPackage().getId();
        this.remainingCredits = userPackage.getRemainingCredits();
        this.purchaseDate = userPackage.getPurchaseDate() != null ? userPackage.getPurchaseDate().getTime() : null;
        this.expiryDate = userPackage.getExpiryDate() != null ? userPackage.getExpiryDate().getTime() : null;
        this.expired = userPackage.isExpired();
    }
}
