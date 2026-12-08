# Defect Report - #142 Double loyalty discount

## Summary

When a customer is both a coupon holder and a loyalty member, the loyalty
discount is applied twice, over-discounting the order.

## Steps to reproduce

1. Start from a price of `1000.00`.
2. Apply the 10% coupon and the 5% loyalty discount.
3. Read `finalPrice(...)`.

## Expected

10% + 5% = 15% off -> `850.00`.

## Actual

`800.00` (the loyalty 5% was counted twice: 10% + 5% + 5% = 20%, hitting the cap).

## Root cause

In `DiscountService.finalPrice`, the loyalty percentage was added once for the
`loyalty` flag and a second time in a redundant `if (coupon && loyalty)` branch:

```java
if (loyalty) {
    total = total.add(LOYALTY_PCT);
}
if (coupon && loyalty) {          // redundant - double counts loyalty
    total = total.add(LOYALTY_PCT);
}
```

## Fix

Removed the redundant `if (coupon && loyalty)` block. The combination is now the
plain sum of each enabled discount, capped at 20%.

## Evidence

| File | Result |
|---|---|
| `output/before_fix.txt` | `Tests run: 11, Failures: 3` - expected 850.00 but was 800.00 |
| `output/after_fix.txt` | `Tests run: 11, Failures: 0` - BUILD SUCCESS |

## Regression protection

`DiscountServiceTest.couponAndLoyaltyDoNotDoubleCount` (tagged `smoke`) fails on
the buggy code and passes after the fix. The parameterised `priceMatrix` also
covers coupon-only, loyalty-only, no-discount, the 20% cap and its boundary.
