package com.finprint.model;

import com.finprint.model.CardTerms.FeeTier;
import java.math.BigDecimal;
import java.util.List;

public final class CardPresets {
    private CardPresets() {}

    public static final List<CardTerms> ALL = List.of(
        new CardTerms("Standard Rewards Card (India)", new BigDecimal("43.2"), new BigDecimal("5"), new BigDecimal("200"),
            true, new BigDecimal("3.5"), new BigDecimal("18"),
            List.of(new FeeTier(new BigDecimal("500"), BigDecimal.ZERO), new FeeTier(new BigDecimal("10000"), new BigDecimal("600")), new FeeTier(new BigDecimal("50000"), new BigDecimal("1100"))),
            List.of("Finance charges: 3.6% per month (43.2% p.a.)", "Interest-free period is void if Total Amount Due is not paid in full.")),
        new CardTerms("BNPL Flexi Pay-in-3", new BigDecimal("36.0"), new BigDecimal("10"), new BigDecimal("250"),
            true, new BigDecimal("0.0"), new BigDecimal("18"),
            List.of(new FeeTier(new BigDecimal("1000"), new BigDecimal("150")), new FeeTier(new BigDecimal("50000"), new BigDecimal("500"))),
            List.of("Overdue balance rolls into 36% p.a. credit line + 18% GST on fees.")),
        new CardTerms("Low-APR Travel Card", new BigDecimal("24.0"), new BigDecimal("5"), new BigDecimal("100"),
            false, new BigDecimal("1.5"), new BigDecimal("18"),
            List.of(new FeeTier(new BigDecimal("500"), BigDecimal.ZERO), new FeeTier(new BigDecimal("50000"), new BigDecimal("500"))),
            List.of("2% monthly APR (24% p.a.) with low 1.5% forex markup."))
    );
}
