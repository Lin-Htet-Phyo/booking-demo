package bookingdemo.dto;

import bookingdemo.entity.Country;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CountryDto {
    private Long id;
    @NotBlank(message = "Country name cannot be blank")
    private String name;
    @NotBlank(message = "Country code cannot be blank")
    private String code;
    private String createdBy;
    private String updatedBy;
    private Long createdAt;
    private Long updatedAt;

    public CountryDto(Country country) {
        this.id = country.getId();
        this.name = country.getName();
        this.code = country.getCode();
        this.createdBy = country.getCreatedBy();
        this.updatedBy = country.getUpdatedBy();
        this.createdAt = country.getCreatedAt() != null ? country.getCreatedAt().getTime() : null;
        this.updatedAt = country.getUpdatedAt() != null ? country.getUpdatedAt().getTime() : null;
    }
}
