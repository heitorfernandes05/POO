package spotifum.model;
import java.io.Serializable;

public class FreePlan extends SubscriptionPlan implements Serializable {
    private static final long serialVersionUID = 1L;

    public FreePlan() {
        super(Plan.FREE);
    }


    public boolean allowsLibraryAccess() {
        return false;
    }

    public boolean allowsEnableOrDisableShuffle() {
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

    @Override
    public String toString() {
        return "FreePlan{" +
                "plan=" + getPlan() +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        FreePlan freePlan = (FreePlan) obj;

        return getPlan() == freePlan.getPlan();
    }

    @Override
    public FreePlan clone() {
        return new FreePlan();
    }
}
