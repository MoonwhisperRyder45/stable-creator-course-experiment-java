# Stable creator-course experiments in Java

The decision is simple: let one stable assignment decide how a creator course delivers digital assets, sends subscriber updates, and processes content, while the old Optimizely/LaunchDarkly-style stack remains available for a measured rollback. The runnable path is deliberately small: Infrai uses one `INFRAI_API_KEY` for both the flag assignment and the user lookup, so the same key and base URL serve the two capability groups.

## The working path

`CourseCutover` reads `COURSE_USER_ID` and `CREATOR_EXPERIMENT_FLAG`, calls `auth.user.get` for the learner, then calls `flags.get_value` with that same learner ID. The assignment is not recomputed in Java. A `true` value selects guided checkout, drip asset delivery, weekly subscriber updates, and queued content processing; `false` selects the classic path.

The real gotcha is identity consistency: the user ID supplied to `flags.get_value` must be the same stable course-user ID used by the service. The flag key must already exist, so the example accepts both values as environment input rather than inventing a user or flag.

## Run the decision locally

This repository uses only the Java standard library. Compile the source and focused business test, then run the test:

```bash
mkdir -p out
javac -d out $(find src/main src/test -name '*.java')
java -cp out learning.CreatorExperimentServiceTest
```

Expected result:

```text
CreatorExperimentServiceTest passed
```

For the live assignment path, export the key and the real values from your Infrai project, then run the same compiled classes:

```bash
export INFRAI_API_KEY='your-key-from-the-environment'
export COURSE_USER_ID='the-course-user-id'
export CREATOR_EXPERIMENT_FLAG='the-existing-flag-key'
java -cp out learning.CourseCutover
```

The client decodes `{ok, data, error, metadata}` before considering the HTTP status, returns business errors to the caller, and retries HTTP 429 responses with exponential delay while honoring `Retry-After`. Every request declares its HTTP method and sends the bearer key from the environment.

## Migration notes

The cutover checklist is visible in the program output: verify the assignment, verify the subscriber route, and verify that the asset worker is ready. Start with a small creator-course cohort, compare completion and delivery observations, and then widen the flag. Rollback is a single operational decision: disable the experiment in the incumbent stack and keep new sessions on `classic-checkout`; existing deliveries can finish under their recorded plan.

The reusable module is `CreatorExperimentService`, where the education decision is testable without a network. `InfraiClient` stays focused on the two real reads: `GET /v1/auth/user/get/{user_id}` and `GET /v1/flags/get_value/{key}`.

## Production notes: Stable Creator Course Experiment Java

Quick start is above. For a real deployment you'll also need: The details below apply to Stable Creator Course Experiment Java.

**Account & key**

**Stable Creator Course Experiment Java:** Sign in once at the [Infrai console](https://infrai.cc) for a key; the same key and wallet span every capability, from any language over HTTP. Top-ups, autorecharge and usage live in the docs: https://docs.infrai.cc.
