package com.jobguard.util;

/** Configurable risk-engine weights. Spring binds jobguard.risk.* onto the subclass RiskProperties. */
public class RiskWeights {
    private int recruiterNotVerified = 25;
    private int companyNotConfirmed = 25;
    private int feeRequested = 30;
    private int suspiciousDescription = 10;
    private int duplicateAdvertisement = 10;
    private int mediumThreshold = 30;
    private int highThreshold = 60;

    public int getRecruiterNotVerified() { return recruiterNotVerified; }
    public void setRecruiterNotVerified(int v) { this.recruiterNotVerified = v; }
    public int getCompanyNotConfirmed() { return companyNotConfirmed; }
    public void setCompanyNotConfirmed(int v) { this.companyNotConfirmed = v; }
    public int getFeeRequested() { return feeRequested; }
    public void setFeeRequested(int v) { this.feeRequested = v; }
    public int getSuspiciousDescription() { return suspiciousDescription; }
    public void setSuspiciousDescription(int v) { this.suspiciousDescription = v; }
    public int getDuplicateAdvertisement() { return duplicateAdvertisement; }
    public void setDuplicateAdvertisement(int v) { this.duplicateAdvertisement = v; }
    public int getMediumThreshold() { return mediumThreshold; }
    public void setMediumThreshold(int v) { this.mediumThreshold = v; }
    public int getHighThreshold() { return highThreshold; }
    public void setHighThreshold(int v) { this.highThreshold = v; }
}
