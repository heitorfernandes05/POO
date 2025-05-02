package spotifum.model;

public interface SubscriptionPlan {
    boolean allowsLibraryAccess();
    boolean allowsDisableShuffle();
    boolean allowsManualPlaylistCreation();
    boolean allowsPersonalizedPlaylistCreation();
    boolean allowsSkippingBackward();
}
