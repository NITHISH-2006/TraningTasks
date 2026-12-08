# String Immutability and Thread-safety - Day 13 Set 3

## String is immutable

`String` has no mutating methods: `trim`, `substring`, `toUpperCase`, `replace`
and `concat` all return a **new** `String`. The original object never changes.
Benefits: safe sharing/caching (the string constant pool), safe use as `HashMap`
keys, and no accidental aliasing between callers.

## StringBuilder vs StringBuffer

| Type | Mutable | Synchronised | Use when |
|---|---|---|---|
| `String` | no | n/a | fixed text, keys, small concatenations |
| `StringBuilder` | yes | no | building text in one thread (default choice) |
| `StringBuffer` | yes | yes | the same builder is shared by multiple threads |

`StringBuffer.append` is a `synchronized` method, so concurrent appends cannot
interleave mid-update. `StringBuilder.append` is not synchronised and can lose or
corrupt characters if two threads append at the same instant. The program proves
this deterministically with reflection:

```text
append synchronised? StringBuilder=false, StringBuffer=true
```

A live race would be non-deterministic, so the reflection check is used as the
stable evidence; the `StringBuffer` output length is always correct under
concurrency, the `StringBuilder` length is not guaranteed.

## Immutable record

`AttendanceRecord` is a `record`: its components are `final`, it exposes only
accessors, and the compact constructor validates the status. Wrapping a
collection with `List.copyOf(...)` gives an unmodifiable snapshot, as shown when
the source list is cleared but the snapshot keeps its rows.
