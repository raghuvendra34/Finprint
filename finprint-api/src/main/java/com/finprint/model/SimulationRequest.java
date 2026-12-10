package com.finprint.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record SimulationRequest(
    @NotNull @Positive BigDecimal spend,
    BigDecimal monthlyPay,
    @Min(0) int missedMonth,
    @NotNull @Valid CardTerms terms
) {}
