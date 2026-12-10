package com.finprint.engine;

import com.finprint.model.CardTerms;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Stream;

public final class TrapDetector {

    public static List<String> detectTraps(CardTerms t) {
        return Stream.of(
            t.annualApr().compareTo(new BigDecimal("36")) > 0 ? "High APR Trap: " + t.annualApr() + "%/yr" : "",
            t.losesGraceOnPartialPay() ? "Grace Period Forfeiture: Partial payment voids interest-free days on new spends" : "",
            t.forexMarkupPct().compareTo(new BigDecimal("2.5")) > 0 ? "Steep Forex Fee: " + t.forexMarkupPct() + "% + tax" : ""
        ).filter(s -> !s.isBlank()).toList();
    }
}
