
package edu.team.market.model;

import java.time.LocalDate;
import java.math.BigDecimal;
import jakarta.validation.constraints.*;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("products")
public class Product extends Entry {
    @NotBlank public String name;
    @NotBlank public String description;
    @NotBlank public String category;
    @NotNull @Positive @Digits(integer=8, fraction=2) public BigDecimal price;
    @NotNull @PositiveOrZero public Integer quantity;
     public String imageUrl;
    @NotBlank public String sellerId;
    @NotBlank @Pattern(regexp="Available|Out of Stock|Discontinued") public String status;
}
