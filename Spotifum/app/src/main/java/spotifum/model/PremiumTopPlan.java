package spotifum.model;

public class PremiumTopPlan extends SubscriptionPlan {

    public PremiumTopPlan() {
        super(Plan.PREMIUM_TOP);
    }

    public boolean allowsLibraryAccess() {
        return true;
    }

    public boolean allowsDisableShuffle() {
        return true;
    }

    public boolean allowsManualPlaylistCreation() {
        return true;
    }

    public boolean allowsPersonalizedPlaylistCreation() {
        return true;
    }

    public boolean allowsSkippingBackward() {
        return true;
    }


    @Override
    public String toString() {
        return "PremiumTopPlan{" +
                "plan=" + getPlan() +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        if (!super.equals(obj)) return false;

        PremiumTopPlan that = (PremiumTopPlan) obj;

        return getPlan() == that.getPlan();
    }

    @Override
    public PremiumTopPlan clone() {
        return new PremiumTopPlan();
    }
}
