package spotifum.model;

public abstract class SubscriptionPlan {
    public enum Plan {
        FREE, 
        PREMIUM_BASE, 
        PREMIUM_TOP
    };

    private Plan plan;

    public SubscriptionPlan(Plan plan) {
        this.plan = plan;
    }


    public Plan getPlan() {
        return plan;
    }

    public void setPlan(Plan plan) {
        this.plan = plan;
    }


    public abstract boolean allowsLibraryAccess();
    public abstract boolean allowsDisableShuffle();
    public abstract boolean allowsManualPlaylistCreation();
    public abstract boolean allowsPersonalizedPlaylistCreation();
    public abstract boolean allowsSkippingBackward();

}
