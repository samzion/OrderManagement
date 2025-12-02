package com.samson.orderManagement.OrderManagement.models.requests;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

@Data @Setter @Getter @AllArgsConstructor @NoArgsConstructor
public class CheckOutRequest {
    @NotNull(message = "Cart ID is required")
    @Positive(message = "Cart ID must be positive")
    private  Integer cartId;
    private boolean payLater;

}
