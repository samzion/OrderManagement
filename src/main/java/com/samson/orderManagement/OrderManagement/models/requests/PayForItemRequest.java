package com.samson.orderManagement.OrderManagement.models.requests;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

@Data
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class PayForItemRequest {

    @Positive
    @NotNull
    private Integer productId;

    @Positive
    private Integer quantity;

    private boolean payLater;

}

