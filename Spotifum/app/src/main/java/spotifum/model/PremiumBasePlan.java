package spotifum.model;

public class PremiumBasePlan implements SubscriptionPlan {

    @Override
    public boolean allowsLibraryAccess() {
        return true;
    }

    @Override
    public boolean allowsDisableShuffle() {
        return true;
    }

    @Override
    public boolean allowsManualPlaylistCreation() {
        return true;
    }

    @Override
    public boolean allowsPersonalizedPlaylistCreation() {
        return false;
    }

    @Override
    public boolean allowsSkippingBackward() {
        return true;
    }

}
