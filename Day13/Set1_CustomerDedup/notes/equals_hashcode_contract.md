# equals / hashCode Contract - Day 13 Set 1

`Customer` matches records on the **normalised email** (trimmed + lower-cased).

## The contract

1. **Consistency with hashCode:** equal objects must return the same hash code.
   `Customer.hashCode()` is derived from `normalizedEmail()`, the same field used
   by `equals`, so two customers with `" A@Mail.com "` and `"a@mail.com"` are
   equal and hash to the same bucket.
2. **Reflexive:** `x.equals(x)` is always true.
3. **Symmetric:** `x.equals(y)` implies `y.equals(x)` (both compare emails).
4. **Transitive:** email equality is transitive.
5. **Consistent:** repeated calls return the same result while fields are fixed
   (all customer fields are final).
6. **Non-null:** `equals(null)` and a different type both return `false`
   (guarded by `instanceof Customer`).

## Why this matters for HashSet

`HashSet` first hashes the element to pick a bucket, then calls `equals` inside
that bucket. If `hashCode` disagreed with `equals` (for example hashing the raw
un-normalised email), equal customers could land in different buckets and never
be compared - duplicates would survive. Deriving both from `normalizedEmail()`
prevents that.

## Record comparison

`CustomerRecord`'s compiler-generated `equals`/`hashCode` use **all** components.
It therefore de-duplicates only rows that match on name, email, phone and
channel, whereas `Customer` de-duplicates by email alone. That is why the run
removes 3 duplicates with `Customer` but only 2 with `CustomerRecord`.
