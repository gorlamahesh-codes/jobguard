package com.jobguard.util;

import com.jobguard.enums.RiskLevel;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Pure rule-based scoring (no Spring, no database) so it is easy to unit-test.
 * The score is a heuristic warning-sign counter, NOT a calibrated fraud probability.
 */
public final class RiskCalculator {
    private RiskCalculator() {}

    public static final String DISCLAIMER =
            "This is a heuristic risk indicator, not a fraud probability. A low score does not prove a job is genuine, "
          + "and a high score does not by itself prove fraud. Always verify independently.";

    private static final List<String> SUSPICIOUS_PHRASES = List.of(
            "registration fee", "security deposit", "processing fee", "training fee", "refundable deposit",
            "advance payment", "pay a small fee", "pay to", "send money", "gift card", "kit charges",
            "offer letter fee", "whatsapp only", "contact on whatsapp", "telegram", "no interview",
            "without interview", "guaranteed job", "100% placement", "100% guaranteed", "earn per day",
            "earn daily", "earn upto", "bank details", "aadhaar number", "otp", "immediate joining without");

    public record Facts(boolean recruiterVerified, boolean companyConfirmed, boolean feeRequested,
                        List<String> suspiciousPhrases, boolean duplicate) {}

    public record Indicator(String code, String title, int points, String explanation) {}

    public record Result(int score, RiskLevel level, List<Indicator> indicators) {}

    public static Result evaluate(Facts f, RiskWeights w) {
        List<Indicator> list = new ArrayList<>();
        if (!f.recruiterVerified()) {
            list.add(new Indicator("RECRUITER_NOT_VERIFIED", "Recruiter not verified", w.getRecruiterNotVerified(),
                    "The recruiter email is missing, uses a free/personal email domain, or does not match any company "
                  + "verified on JobGuard. This does not mean the recruiter is fake; JobGuard simply has no verification for them."));
        }
        if (!f.companyConfirmed()) {
            list.add(new Indicator("COMPANY_NOT_CONFIRMED", "Company identity not confirmed", w.getCompanyNotConfirmed(),
                    "No company with this name has been verified by a JobGuard administrator. Confirm the company on its "
                  + "official website and check that the job appears on its own careers page."));
        }
        if (f.feeRequested()) {
            list.add(new Indicator("FEE_REQUESTED", "Recruitment fee requested", w.getFeeRequested(),
                    "Genuine employers do not normally charge candidates for interviews, training, kits or offer letters. "
                  + "Requests for money are one of the most common recruitment-scam patterns."));
        }
        if (f.suspiciousPhrases() != null && !f.suspiciousPhrases().isEmpty()) {
            list.add(new Indicator("SUSPICIOUS_DESCRIPTION", "Suspicious wording in description", w.getSuspiciousDescription(),
                    "The description contains phrases often seen in scam adverts: " + String.join(", ", f.suspiciousPhrases()) + "."));
        }
        if (f.duplicate()) {
            list.add(new Indicator("DUPLICATE_ADVERTISEMENT", "Duplicate advertisement", w.getDuplicateAdvertisement(),
                    "The same link, or the same company and job title, has already been submitted to JobGuard. "
                  + "Duplicates can mean a widely re-posted genuine job, or a mass-posted scam."));
        }
        int score = Math.min(100, Math.max(0, list.stream().mapToInt(Indicator::points).sum()));
        return new Result(score, levelFor(score, w), list);
    }

    public static RiskLevel levelFor(int score, RiskWeights w) {
        if (score >= w.getHighThreshold()) return RiskLevel.HIGH;
        if (score >= w.getMediumThreshold()) return RiskLevel.MEDIUM;
        return RiskLevel.LOW;
    }

    /** Wording of the status never claims a job is "genuine" or "fraudulent". */
    public static String statusFor(RiskLevel level) {
        return switch (level) {
            case LOW -> "FEW_WARNING_SIGNS";
            case MEDIUM -> "CAUTION_ADVISED";
            case HIGH -> "HIGH_CAUTION";
        };
    }

    public static List<String> findSuspiciousPhrases(String... texts) {
        StringBuilder sb = new StringBuilder();
        for (String t : texts) if (t != null) sb.append(' ').append(t);
        String hay = sb.toString().toLowerCase(Locale.ROOT);
        List<String> found = new ArrayList<>();
        for (String p : SUSPICIOUS_PHRASES) {
            boolean match = p.equals("otp") ? hay.matches("(?s).*\\botp\\b.*") : hay.contains(p);
            if (match) found.add(p);
        }
        return found;
    }

    public static List<String> recommendations(Result r) {
        List<String> rec = new ArrayList<>();
        rec.add("Never pay money to get a job, interview, training, kit or offer letter.");
        rec.add("Find the same vacancy on the company's official careers page before sharing personal documents.");
        rec.add("Check that the recruiter's email domain matches the company's official website.");
        rec.add("Do not share Aadhaar, PAN, bank, card or OTP details before a verified, written offer.");
        for (Indicator i : r.indicators()) {
            if (i.code().equals("FEE_REQUESTED")) rec.add("Walk away from any process that asks you to pay. If you already paid, report it at cybercrime.gov.in or call 1930 (India).");
            if (i.code().equals("SUSPICIOUS_DESCRIPTION")) rec.add("Be cautious of vague duties, guaranteed jobs, WhatsApp/Telegram-only contact and no-interview hiring.");
            if (i.code().equals("DUPLICATE_ADVERTISEMENT")) rec.add("Search for the company name together with the words 'scam' or 'reviews' to see what others report.");
        }
        if (r.level() == RiskLevel.LOW) rec.add("Few warning signs were detected, but this does not confirm the job is genuine. Keep verifying.");
        return rec;
    }
}
