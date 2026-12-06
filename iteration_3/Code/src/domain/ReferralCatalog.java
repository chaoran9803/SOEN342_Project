package domain;

import java.util.ArrayList;
import java.util.List;

public class ReferralCatalog {

    private List<Referral> referrals = new ArrayList<>();

    public Referral createReferral(Patient patient, String referringProfessional, Specialty specialty,
                                   String clinicalReason, String priority) {
        Referral referral = new Referral(generateId(), patient, referringProfessional, specialty, clinicalReason,
                priority);
        referrals.add(referral);
        return referral;
    }

    public void add(Referral referral) {
        referrals.add(referral);
    }

    public Referral findReferral(String referralId) {
        for (Referral referral : referrals) {
            if (referral.getReferralId().equalsIgnoreCase(referralId)) {
                return referral;
            }
        }
        return null;
    }

    public boolean hasValidReferral(Patient patient, HealthcareProfessional professional) {
        for (Referral referral : referrals) {
            if (referral.isValidFor(patient, professional)) {
                return true;
            }
        }
        return false;
    }

    public Referral findValidReferral(Patient patient, HealthcareProfessional professional) {
        for (Referral referral : referrals) {
            if (referral.isValidFor(patient, professional)) {
                return referral;
            }
        }
        return null;
    }

    private String generateId() {
        return "R" + (referrals.size() + 1);
    }
}
