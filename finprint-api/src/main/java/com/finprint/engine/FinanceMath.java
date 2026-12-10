package com.finprint.engine;

import com.finprint.model.CardTerms.FeeTier;
import java.math.BigDecimal;
import java.util.List;
import static java.math.RoundingMode.HALF_UP;

public final class FinanceMath {

    public static BigDecimal cycleInterest(BigDecimal bal, BigDecimal aprPct, int days) {
        return bal.multiply(aprPct).multiply(BigDecimal.valueOf(days)).divide(BigDecimal.valueOf(36500), 2, HALF_UP);
    }

    public static BigDecimal taxOnly(BigDecimal amt, BigDecimal taxPct) {
        return amt.multiply(taxPct.movePointLeft(2)).setScale(2, HALF_UP);
    }

    public static BigDecimal lateFeeFor(BigDecimal bal, List<FeeTier> tiers) {
        return bal.signum() <= 0 || tiers.isEmpty() ? BigDecimal.ZERO
            : tiers.stream().filter(t -> bal.compareTo(t.maxBalance()) <= 0).findFirst().orElse(tiers.getLast()).fee();
    }

    public static BigDecimal minDue(BigDecimal bal, BigDecimal pct, BigDecimal floor) {
        return bal.min(bal.multiply(pct.movePointLeft(2)).setScale(2, HALF_UP).max(floor));
    }
}
