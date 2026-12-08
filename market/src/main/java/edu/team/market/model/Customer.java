
package edu.team.market.model;

import java.time.LocalDate;
import java.math.BigDecimal;
import jakarta.validation.constraints.*;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("customers")
public class Customer extends Entry {
    @NotBlank public String firstName;
    @NotBlank public String lastName;
    @Email @NotBlank public String email;
    @NotBlank public String phone;
    @NotBlank public String shippingAddress;
    @NotBlank public String city;
     public String country;
}
