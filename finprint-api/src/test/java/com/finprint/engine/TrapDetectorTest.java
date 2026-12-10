package com.finprint.engine;

import com.finprint.model.CardTerms;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;

class TrapDetectorTest {

    @Test
    void flagsAllHiddenFeeTraps() {
        var predatory = new CardTerms("Predatory Card", new BigDecimal("42"), new BigDecimal("5"), new BigDecimal("200"), true, new BigDecimal("3.5"), new BigDecimal("18"), List.of(), List.of());
        assertThat(TrapDetector.detectTraps(predatory)).hasSize(3).anyMatch(s -> s.contains("High APR")).anyMatch(s -> s.contains("Grace Period")).anyMatch(s -> s.contains("Forex"));
    }

    @Test
    void returnsEmptyForCleanCard() {
        var clean = new CardTerms("Fair Card", new BigDecimal("24"), new BigDecimal("5"), new BigDecimal("100"), false, new BigDecimal("1.5"), new BigDecimal("18"), List.of(), List.of());
        assertThat(TrapDetector.detectTraps(clean)).isEmpty();
    }
}
