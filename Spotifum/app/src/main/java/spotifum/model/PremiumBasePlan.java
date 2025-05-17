package spotifum.model;
import java.io.Serializable;

public class PremiumBasePlan extends SubscriptionPlan implements Serializable {
    private static final long serialVersionUID = 1L;

    public PremiumBasePlan() {
        super(Plan.PREMIUM_BASE);
    }

    public boolean allowsLibraryAccess() {
        return true;
    }

    public boolean allowsEnableOrDisableShuffle() {
        return true;
    }

    public boolean allowsManualPlaylistCreation() {
        return true;
    }

    public boolean allowsPersonalizedPlaylistCreation() {
        return false;
    }

    public boolean allowsSkippingBackward() {
        return true;
    }


    @Override
    public String toString() {
        return "PremiumBasePlan{" +
                "plan=" + getPlan() +
                '}';
    }
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        if (!super.equals(obj)) return false;

        PremiumBasePlan that = (PremiumBasePlan) obj;

        return getPlan() == that.getPlan();
    }

    @Override
    public PremiumBasePlan clone() {
        return new PremiumBasePlan();
    }
}
