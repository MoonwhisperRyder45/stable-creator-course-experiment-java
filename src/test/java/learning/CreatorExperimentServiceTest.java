package learning;

public final class CreatorExperimentServiceTest {
    public static void main(String[] args) {
        CreatorExperimentService.DeliveryPlan plan = new CreatorExperimentService().plan("student-17", "course-checkout", true);
        if (!"guided-checkout".equals(plan.cohort()) || !"drip".equals(plan.assetDelivery())
                || !"weekly".equals(plan.operations().get("subscriberUpdates"))) {
            throw new AssertionError("enabled learners must receive the guided course plan");
        }
        System.out.println("CreatorExperimentServiceTest passed");
    }
}
