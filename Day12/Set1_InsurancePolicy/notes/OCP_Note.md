# Open/Closed Principle Note - Day 12 Set 1

Task 5 asked for a `Home` policy added **without modifying existing classes**.

- `HomePolicy` is a new subclass of `Policy`; `PolicyStatus`, `Policy`,
  `MotorPolicy`, `HealthPolicy` and `TravelPolicy` are untouched.
- `InsuranceApp` already loops over `Policy[]`, so it prices the new product with
  no change to the loop or to any `if/switch` dispatch.
- The abstraction (`Policy.calculatePremium()` / `product()`) is **closed for
  modification** but the hierarchy is **open for extension**.

This is exactly the Open/Closed Principle. If instead a single `Policy` class
held a `switch (type)` for every premium formula, adding Home would force edits
to that tested class - the OCP violation this design avoids.
