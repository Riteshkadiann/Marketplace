
package edu.team.market.model;

import java.time.LocalDate;
import java.math.BigDecimal;
import jakarta.validation.constraints.*;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("sellers")
public class Seller extends Entry {
    @NotBlank public String name;
    @NotBlank public String businessName;
    @Email @NotBlank public String email;
    @NotBlank public String phone;
    @NotBlank public String address;
    @NotNull public LocalDate registrationDate;
    @NotBlank @Pattern(regexp="Active|Inactive") public String status;
}
