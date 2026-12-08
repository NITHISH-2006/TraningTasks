# String Building - Timing Note (Day 13 Set 2)

Task 1 builds a 1,000-line invoice three ways and records the wall-clock time in
`output/console_output.txt`.

| Approach | Why |
|---|---|
| `String` concatenation (`s += ...`) | `String` is immutable, so every `+=` allocates a new `String` and copies the previous content. Cost is roughly **O(n²)** in the number of characters. |
| `StringBuilder` | A single growable `char` buffer, **O(n)**. Not synchronised, so fastest for single-threaded building. |
| `StringBuffer` | Same API but internally **synchronised**, so safe across threads at the cost of a small lock overhead. |

Expected ordering on the recorded run: `StringBuilder` <= `StringBuffer` <<
`concatenation`. Exact milliseconds depend on the machine and JIT warm-up, which
is why the table is regenerated on every run instead of hard-coded.

Rule of thumb: use `StringBuilder` inside a single method, `StringBuffer` only
when the same builder must be mutated by multiple threads (rare - prefer passing
immutable results instead).

## Formatting

- `String.format` with `%-26s %4d %12.2f` produces aligned columns.
- A text block (`""" ... """`) holds a multi-line template; `.formatted(...)`
  fills the placeholders, avoiding escaped `\n` everywhere.
- `CurrencyFormatter` (a `final` class) centralises the rupee symbol/format.
