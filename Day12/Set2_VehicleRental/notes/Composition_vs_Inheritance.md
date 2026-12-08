# Composition versus Inheritance - Day 12 Set 2

- `Rental` **composes** a `Vehicle` and a `Customer` (HAS-A). A rental is not a
  kind of vehicle or a kind of customer, so inheritance would be wrong.
- Composition lets a `Rental` point at any `Vehicle` subtype (Car/Bike/Van) and
  any customer independently, and both can be swapped without a class explosion
  (`CarRentalWithCustomer`, `BikeRentalWithCustomer`, ...).
- Inheritance is kept only where the "is-a" test genuinely holds:
  `Car extends Vehicle`, `Bike extends Vehicle`, `Van extends Vehicle`.
- `Insurable` is an interface because insurance is a **capability** that can be
  mixed into selected types (Car, Van) without forcing it on Bike.

Rule of thumb: prefer composition for reuse and flexibility; use inheritance for
true subtype relationships and shared, invariant behaviour (here, registration
validation and the daily rate).
