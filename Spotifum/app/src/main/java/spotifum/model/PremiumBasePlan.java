package spotifum.model;

public class PremiumBasePlan extends SubscriptionPlan {

    public PremiumBasePlan() {
        super(Plan.PREMIUM_BASE);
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
        return false;
    }

    public boolean allowsSkippingBackward() {
        return true;
    }

}
