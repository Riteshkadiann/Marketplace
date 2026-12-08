
package edu.team.market.model;

import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public record Checkout(@NotBlank String customerId, @NotBlank String shippingAddress,
                       @NotEmpty @Size(max=100) List<@NotNull @Valid Item> items) {
    public record Item(@NotBlank String productId, @NotNull @Min(1) @Max(100000) Integer quantity) {}
}
