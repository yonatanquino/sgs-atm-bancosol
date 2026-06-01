package com.example.sgsatm.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class CashInventoryForm {
    @NotNull(message = "{validation.inventory.quantity}")
    @Min(value = 0, message = "{validation.inventory.quantityNonNegative}")
    private Integer quantityAvailable;

    @NotNull(message = "{validation.inventory.minimum}")
    @Min(value = 0, message = "{validation.inventory.minimumNonNegative}")
    private Integer minimumStock;

    @NotNull(message = "{validation.inventory.reorder}")
    @Min(value = 0, message = "{validation.inventory.reorderNonNegative}")
    private Integer reorderPoint;

    public Integer getQuantityAvailable() { return quantityAvailable; }
    public void setQuantityAvailable(Integer quantityAvailable) { this.quantityAvailable = quantityAvailable; }
    public Integer getMinimumStock() { return minimumStock; }
    public void setMinimumStock(Integer minimumStock) { this.minimumStock = minimumStock; }
    public Integer getReorderPoint() { return reorderPoint; }
    public void setReorderPoint(Integer reorderPoint) { this.reorderPoint = reorderPoint; }
}
