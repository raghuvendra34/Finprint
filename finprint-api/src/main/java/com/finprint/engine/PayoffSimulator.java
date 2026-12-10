package com.finprint.engine;

import com.finprint.model.*;
import com.finprint.model.SimulationResult.MonthlySnapshot;
import java.math.BigDecimal;
import java.util.ArrayList;
import static java.math.BigDecimal.ZERO;

public final class PayoffSimulator {
    private static final int MAX_MONTHS = 60;

    public static SimulationResult simulate(SimulationRequest req) {
        var t = req.terms();
        var bal = req.spend();
        var totalPaid = ZERO;
        var totalCharges = ZERO;
        var schedule = new ArrayList<MonthlySnapshot>();

        for (int m = 1; m <= MAX_MONTHS && bal.signum() > 0; m++) {
            boolean fullM1 = m == 1 && req.missedMonth() != 1 && req.monthlyPay() != null && req.monthlyPay().compareTo(bal) >= 0;
            var interest = fullM1 ? ZERO : FinanceMath.cycleInterest(bal, t.annualApr(), 30);
            var fee = m == req.missedMonth() ? FinanceMath.lateFeeFor(bal, t.lateFeeTiers()) : ZERO;
            var tax = FinanceMath.taxOnly(interest.add(fee), t.taxPct());
            var totalDue = bal.add(interest).add(fee).add(tax);
            var targetPay = req.monthlyPay() != null ? req.monthlyPay() : FinanceMath.minDue(totalDue, t.minDuePercent(), t.minDueFloor());
            var pay = m == req.missedMonth() ? ZERO : totalDue.min(targetPay);
            var closing = totalDue.subtract(pay);

            schedule.add(new MonthlySnapshot(m, bal, interest, fee, tax, pay, closing));
            totalPaid = totalPaid.add(pay);
            totalCharges = totalCharges.add(interest).add(fee).add(tax);
            bal = closing;
        }
        return new SimulationResult(schedule.size(), bal.signum() > 0, totalPaid, totalCharges, TrapDetector.detectTraps(t), schedule);
    }
}
