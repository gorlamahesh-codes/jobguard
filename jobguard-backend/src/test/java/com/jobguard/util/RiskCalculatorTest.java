package com.jobguard.util;

import com.jobguard.enums.RiskLevel;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RiskCalculatorTest {
    private final RiskWeights w = new RiskWeights();

    private RiskCalculator.Result run(boolean recruiterOk, boolean companyOk, boolean fee, List<String> phrases, boolean dup) {
        return RiskCalculator.evaluate(new RiskCalculator.Facts(recruiterOk, companyOk, fee, phrases, dup), w);
    }

    @Test void noIndicatorsGivesLowZero() {
        var r = run(true, true, false, List.of(), false);
        assertEquals(0, r.score());
        assertEquals(RiskLevel.LOW, r.level());
        assertTrue(r.indicators().isEmpty());
    }

    @Test void unverifiedRecruiterAndCompanyIsMedium() {
        var r = run(false, false, false, List.of(), false);
        assertEquals(50, r.score());
        assertEquals(RiskLevel.MEDIUM, r.level());
    }

    @Test void feeAndUnverifiedIsHigh() {
        var r = run(false, false, true, List.of(), false);
        assertEquals(80, r.score());
        assertEquals(RiskLevel.HIGH, r.level());
    }

    @Test void scoreNeverExceeds100() {
        w.setFeeRequested(90);
        var r = run(false, false, true, List.of("telegram"), true);
        assertEquals(100, r.score());
    }

    @Test void thresholdsAreInclusive() {
        assertEquals(RiskLevel.LOW, RiskCalculator.levelFor(29, w));
        assertEquals(RiskLevel.MEDIUM, RiskCalculator.levelFor(30, w));
        assertEquals(RiskLevel.MEDIUM, RiskCalculator.levelFor(59, w));
        assertEquals(RiskLevel.HIGH, RiskCalculator.levelFor(60, w));
    }

    @Test void detectsSuspiciousPhrases() {
        var found = RiskCalculator.findSuspiciousPhrases("Pay a Registration Fee and contact on WhatsApp");
        assertTrue(found.contains("registration fee"));
        assertTrue(found.contains("contact on whatsapp"));
        assertTrue(RiskCalculator.findSuspiciousPhrases("We value teamwork and Java skills").isEmpty());
    }

    @Test void otpMatchesOnlyAsWholeWord() {
        assertTrue(RiskCalculator.findSuspiciousPhrases("share your OTP now").contains("otp"));
        assertTrue(RiskCalculator.findSuspiciousPhrases("hotpot chef wanted").isEmpty());
    }

    @Test void statusNeverSaysGenuine() {
        for (RiskLevel l : RiskLevel.values()) {
            assertFalse(RiskCalculator.statusFor(l).toLowerCase().contains("genuine"));
        }
    }
}
