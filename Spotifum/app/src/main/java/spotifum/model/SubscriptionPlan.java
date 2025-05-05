package spotifum.model;

public abstract class SubscriptionPlan {
    public enum Plan {
        FREE, // Plano gratuito
        PREMIUM_BASE, // Plano premium base
        PREMIUM_TOP
    };

    private Plan plan;

    public Plan getPlan() {
        return plan;
    }
    public abstract boolean allowsLibraryAccess();
    public abstract boolean allowsDisableShuffle();
    public abstract boolean allowsManualPlaylistCreation();
    public abstract boolean allowsPersonalizedPlaylistCreation();
    public abstract boolean allowsSkippingBackward();

}
