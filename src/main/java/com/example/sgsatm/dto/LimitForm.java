package com.example.sgsatm.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class LimitForm {
    @NotNull(message = "{validation.limit.required}")
    @DecimalMin(value = "1.00", message = "{validation.limit.positive}")
    private BigDecimal transactionLimit;

    @NotNull(message = "{validation.limit.duration}")
    private Integer durationHours;

    public BigDecimal getTransactionLimit() { return transactionLimit; }
    public void setTransactionLimit(BigDecimal transactionLimit) { this.transactionLimit = transactionLimit; }
    public Integer getDurationHours() { return durationHours; }
    public void setDurationHours(Integer durationHours) { this.durationHours = durationHours; }
}
