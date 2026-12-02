package learning;

public final class CourseCutover {
    public static void main(String[] args) throws Exception {
        String userId = required("COURSE_USER_ID");
        String flagKey = required("CREATOR_EXPERIMENT_FLAG");
        InfraiClient infrai = new InfraiClient(required("INFRAI_API_KEY"));
        infrai.user(userId);
        boolean enabled = infrai.flagValue(flagKey, userId);
        CreatorExperimentService.DeliveryPlan plan = new CreatorExperimentService().plan(userId, flagKey, enabled);
        System.out.println(plan.summary());
        System.out.println("cutover checklist: assignment read, subscriber route selected, asset worker ready");
        System.out.println("rollback: disable the flag in the incumbent control plane, then keep classic-checkout for new sessions");
    }

    private static String required(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) throw new IllegalArgumentException(name + " is required");
        return value;
    }
}
