package com.finprint.model;

import java.math.BigDecimal;
import java.util.List;

public record SimulationResult(
    int monthsToPayoff,
    boolean cappedAtLimit,
    BigDecimal totalPaid,
    BigDecimal totalInterestAndFees,
    List<String> traps,
    List<MonthlySnapshot> schedule
) {
    public record MonthlySnapshot(int month, BigDecimal opening, BigDecimal interest, BigDecimal fees, BigDecimal tax, BigDecimal payment, BigDecimal closing) {}
}
