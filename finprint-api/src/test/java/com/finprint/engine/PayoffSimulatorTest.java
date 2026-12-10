package com.finprint.engine;

import com.finprint.model.*;
import com.finprint.model.CardTerms.FeeTier;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;

class PayoffSimulatorTest {

    private static final CardTerms STANDARD = new CardTerms(
        "Classic Rewards", new BigDecimal("42"), new BigDecimal("5"), new BigDecimal("200"),
        true, new BigDecimal("3.5"), new BigDecimal("18"),
        List.of(new FeeTier(new BigDecimal("500"), BigDecimal.ZERO), new FeeTier(new BigDecimal("20000"), new BigDecimal("900"))),
        List.of()
    );

    @Test
    void paysZeroInterestWhenClearedInMonthOne() {
        var res = PayoffSimulator.simulate(new SimulationRequest(new BigDecimal("10000"), new BigDecimal("10000"), 0, STANDARD));
        assertThat(res.monthsToPayoff()).isEqualTo(1);
        assertThat(res.totalInterestAndFees()).isEqualByComparingTo("0");
    }

    @Test
    void exposesMinimumDueDebtTrap() {
        var res = PayoffSimulator.simulate(new SimulationRequest(new BigDecimal("50000"), null, 0, STANDARD));
        assertThat(res.monthsToPayoff()).isGreaterThan(36);
        assertThat(res.totalInterestAndFees()).isGreaterThan(new BigDecimal("25000"));
    }

    @Test
    void capsNegativeAmortizationAtSixtyMonths() {
        var res = PayoffSimulator.simulate(new SimulationRequest(new BigDecimal("50000"), new BigDecimal("500"), 0, STANDARD));
        assertThat(res.monthsToPayoff()).isEqualTo(60);
        assertThat(res.cappedAtLimit()).isTrue();
    }

    @Test
    void appliesLateFeeAndZeroPaymentOnMissedMonth() {
        var res = PayoffSimulator.simulate(new SimulationRequest(new BigDecimal("10000"), new BigDecimal("5000"), 1, STANDARD));
        assertThat(res.schedule().getFirst().fees()).isEqualByComparingTo("900");
        assertThat(res.schedule().getFirst().payment()).isEqualByComparingTo("0");
    }
}
