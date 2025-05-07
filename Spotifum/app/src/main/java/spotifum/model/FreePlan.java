package spotifum.model;

public class FreePlan extends SubscriptionPlan {

    public FreePlan() {
        super(Plan.FREE);
    }


    public boolean allowsLibraryAccess() {
        return false;
    }

    public boolean allowsDisableShuffle() {
        return false;
    }

    public boolean allowsManualPlaylistCreation() {
        return false;
    }

    public boolean allowsPersonalizedPlaylistCreation() {
        return false;
    }

    public boolean allowsSkippingBackward() {
        return false;
    }
}
