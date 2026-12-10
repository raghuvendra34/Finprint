package com.finprint.model;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;

public record CardTerms(
    @NotBlank String cardName,
    @NotNull @DecimalMin("0") @DecimalMax("100") BigDecimal annualApr,
    @NotNull @DecimalMin("0") @DecimalMax("100") BigDecimal minDuePercent,
    @NotNull @DecimalMin("0") BigDecimal minDueFloor,
    boolean losesGraceOnPartialPay,
    @NotNull @DecimalMin("0") BigDecimal forexMarkupPct,
    @NotNull @DecimalMin("0") BigDecimal taxPct,
    @NotNull List<FeeTier> lateFeeTiers,
    List<String> sourceClauses
) {
    public record FeeTier(BigDecimal maxBalance, BigDecimal fee) {}
}
