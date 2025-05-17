package spotifum.model;
import java.io.Serializable;

public abstract class SubscriptionPlan implements Serializable {
    private static final long serialVersionUID = 1L;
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

    public String planToString() {
        switch (plan) {
            case FREE:
                return "Free";
            case PREMIUM_BASE:
                return "Premium Base";
            case PREMIUM_TOP:
                return "Premium Top";
            default:
                return "Unknown Plan";
        }
    }

    public abstract boolean allowsLibraryAccess();
    public abstract boolean allowsEnableOrDisableShuffle();
    public abstract boolean allowsManualPlaylistCreation();
    public abstract boolean allowsPersonalizedPlaylistCreation();
    public abstract boolean allowsSkippingBackward();


    @Override
    public String toString() {
        return "SubscriptionPlan{" +
                "plan=" + plan +
                '}';
    }
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        SubscriptionPlan that = (SubscriptionPlan) obj;

        return plan == that.plan;
    }

    @Override
    public abstract SubscriptionPlan clone();
}
