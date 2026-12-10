package com.finprint.engine;

import com.finprint.model.CardTerms.FeeTier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.math.BigDecimal;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;

class FinanceMathTest {

    @ParameterizedTest
    @CsvSource({"10000,36.5,30,300.00", "50000,42.0,30,1726.03", "0,42.0,30,0.00"})
    void computesDailyCompoundingCycleInterest(BigDecimal bal, BigDecimal apr, int days, BigDecimal expected) {
        assertThat(FinanceMath.cycleInterest(bal, apr, days)).isEqualByComparingTo(expected);
    }

    @ParameterizedTest
    @CsvSource({"1000,18,180.00", "1726.03,18,310.69"})
    void computesTaxOnlyOnCharges(BigDecimal amt, BigDecimal taxPct, BigDecimal expected) {
        assertThat(FinanceMath.taxOnly(amt, taxPct)).isEqualByComparingTo(expected);
    }

    @ParameterizedTest
    @CsvSource({"0,0", "400,0", "4000,500", "12000,900", "50000,900"})
    void resolvesTieredLateFeesWithTopSlabFallback(BigDecimal bal, BigDecimal expected) {
        var tiers = List.of(new FeeTier(new BigDecimal("500"), BigDecimal.ZERO), new FeeTier(new BigDecimal("5000"), new BigDecimal("500")), new FeeTier(new BigDecimal("20000"), new BigDecimal("900")));
        assertThat(FinanceMath.lateFeeFor(bal, tiers)).isEqualByComparingTo(expected);
    }

    @Test
    void enforcesFloorAndBalanceCapOnMinDue() {
        assertThat(FinanceMath.minDue(new BigDecimal("50000"), new BigDecimal("5"), new BigDecimal("200"))).isEqualByComparingTo("2500.00");
        assertThat(FinanceMath.minDue(new BigDecimal("1000"), new BigDecimal("5"), new BigDecimal("200"))).isEqualByComparingTo("200.00");
        assertThat(FinanceMath.minDue(new BigDecimal("150"), new BigDecimal("5"), new BigDecimal("200"))).isEqualByComparingTo("150.00");
    }
}
