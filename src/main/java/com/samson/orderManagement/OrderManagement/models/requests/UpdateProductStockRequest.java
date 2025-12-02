package com.samson.orderManagement.OrderManagement.models.requests;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.AssertTrue;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class UpdateProductStockRequest {

    @NotNull(message = "Product ID is required")
    @Positive(message = "Product ID must be positive")
    private Integer productId;

    @NotNull(message = "updateStockBy is required")
    private Integer updateStockBy;

    @AssertTrue(message = "updateStockBy cannot be zero")
    public boolean isUpdateStockByValid() {
        return updateStockBy != null && updateStockBy != 0;
    }
}
