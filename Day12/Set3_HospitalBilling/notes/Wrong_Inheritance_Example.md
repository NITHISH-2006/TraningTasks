# When Inheritance Would Be Wrong - Day 12 Set 3

## Bad candidate: `InPatientVisit extends Patient`

A tempting shortcut is to let a visit inherit patient data so the visit can call
`getName()`, `getAge()` and so on directly:

```java
class InPatientVisit extends Patient {   // WRONG
    private int days;
}
```

Why this is wrong:

- **Wrong "is-a" test.** An inpatient visit *is not* a patient; it *involves* a
  patient. The superclass methods (`age`, `bloodGroup`, ...) leak onto the visit
  and make no domain sense.
- **Fragile base class.** Any change to `Patient` (adding a field, validation)
  silently changes every visit subclass.
- **Single inheritance limit.** `InPatientVisit` would then be unable to extend
  the real base `Visit`, or would need a deep, brittle hierarchy.
- **Duplicated patient data.** Each visit would carry its own copy instead of
  referencing the one shared patient record.

## Composition alternative (used in the solution)

`Visit` holds a `Patient` and a `Doctor` reference (HAS-A). The visit delegates
identity questions to those objects and stays free to extend the `Visit`
hierarchy. This is the design implemented in `Visit`, `Patient` and `Doctor`.
