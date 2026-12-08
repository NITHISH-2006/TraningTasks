# Day 12 Set 2 - Vehicle Rental System

**Scenario:** A car-rental company rents cars, bikes and vans with different
daily rates and late-fee rules.

## Deliverables

- [`src/day12/set2/rental/`](src/day12/set2/rental/) - `VehicleType`, abstract `Vehicle`, `Car`, `Bike`, `Van`, `Insurable`, `Customer`, `Rental`, `RentalService`, `RentalPrinter`, driver.
- [`output/console_output.txt`](output/console_output.txt) - rental and insurance amounts.
- [`notes/Class_Diagram.md`](notes/Class_Diagram.md) - class diagram.
- [`notes/Composition_vs_Inheritance.md`](notes/Composition_vs_Inheritance.md) - short note on the two design choices.

## Tasks covered

1. `VehicleType` enum carrying a daily rate; abstract `Vehicle.lateFee(int)`.
2. `Car`/`Bike`/`Van` with different rules; encapsulated, validated registration number.
3. `Rental` composes `Vehicle` and `Customer` (HAS-A) and computes the amount.
4. `Insurable` implemented by `Car` and `Van`; abstract class vs interface explained.
5. Former God class split into `Rental`, `RentalService` and `RentalPrinter` (SRP).

## Run

```powershell
$set = "Day12\Set2_VehicleRental"
Remove-Item -Recurse -Force "$set\out" -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force -Path "$set\out" | Out-Null
javac -d "$set\out" (Get-ChildItem "$set\src" -Recurse -Filter *.java | ForEach-Object { $_.FullName })
java -cp "$set\out" day12.set2.rental.RentalApp
```
