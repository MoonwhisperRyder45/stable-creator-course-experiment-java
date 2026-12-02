package learning;

import java.util.Locale;
import java.util.Map;

/** Turns a stable experiment assignment into a course-delivery decision. */
public final class CreatorExperimentService {
    public DeliveryPlan plan(String userId, String flagKey, boolean enabled) {
        if (userId == null || userId.isBlank() || flagKey == null || flagKey.isBlank()) {
            throw new IllegalArgumentException("userId and flagKey are required");
        }
        String cohort = enabled ? "guided-checkout" : "classic-checkout";
        return new DeliveryPlan(userId, flagKey, cohort,
                enabled ? "drip" : "instant", Map.of(
                        "subscriberUpdates", enabled ? "weekly" : "daily",
                        "contentProcessing", enabled ? "queued" : "direct"));
    }

    public record DeliveryPlan(String userId, String flagKey, String cohort,
                               String assetDelivery, Map<String, String> operations) {
        public String summary() {
            return String.format(Locale.ROOT, "%s -> %s (%s delivery)", userId, cohort, assetDelivery);
        }
    }
}
