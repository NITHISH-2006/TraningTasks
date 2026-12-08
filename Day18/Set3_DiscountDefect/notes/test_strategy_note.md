# Test Strategy Note - Day 18 Set 3

## What we automated

| Test | Type | Why automated |
|---|---|---|
| `couponAndLoyaltyDoNotDoubleCount` | Regression (smoke) | Pure business rule; must run on every build to stop #142 returning |
| `priceMatrix` | Parameterised unit | Many discount combinations / cap boundary; cheap and deterministic |
| `rejectsInvalidInputs` | Negative unit | Validates null/zero/negative price and out-of-range extra percent |
| `DiscountServiceLifecycleTest` | Lifecycle/setup | Proves `@BeforeAll`/`@AfterAll` load & release a shared resource once |

Automated tests are the right fit for **deterministic, fast, repeatable** logic:
pricing math, validation, guards, and regressions. They run in ~0.4s on every
`mvn verify`.

## What stays manual / exploratory

| Concern | Why not a unit test |
|---|---|
| Performance (throughput, latency under load) | Needs load harnesses, real data volumes and environment control; better as a benchmark/JMeter run |
| Integration with DB / payment provider | Requires real services, network and credentials (see Set 2 mocks for the unit-level stand-in) |
| UI/UX and visual checks | Subjective, human judgement |
| UAT / business sign-off | Real users validating end-to-end journeys |
| Exploratory testing | Unscripted probing for unknown edge cases |

**Where performance fits:** run functional unit/regression tests on every build,
and schedule performance/load tests separately (e.g. nightly or pre-release)
against a production-like environment. Do not assert wall-clock timings inside
unit tests - they are flaky on shared CI agents.

## Coverage as evidence, not a goal

The service reaches 100% line/branch coverage, but coverage only proves the code
paths were exercised. The manual/exploratory layers above are still required to
prove real-world behaviour.
