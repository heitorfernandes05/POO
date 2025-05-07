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

}
