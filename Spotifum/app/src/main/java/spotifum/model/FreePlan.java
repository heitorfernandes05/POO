package spotifum.model;

public class FreePlan extends SubscriptionPlan {

    @Override
    public boolean allowsLibraryAccess() {
        return false;
    }

    @Override
    public boolean allowsDisableShuffle() {
        return false;
    }

    @Override
    public boolean allowsManualPlaylistCreation() {
        return false;
    }

    @Override
    public boolean allowsPersonalizedPlaylistCreation() {
        return false;
    }

    @Override
    public boolean allowsSkippingBackward() {
        return false;
    }
}
