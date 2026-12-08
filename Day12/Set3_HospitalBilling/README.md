# Day 12 Set 3 - Hospital Billing Model

**Scenario:** A hospital bills outpatient, inpatient and emergency visits using
different rules but a common invoice format.

## Deliverables

- [`src/day12/set3/hospital/`](src/day12/set3/hospital/) - `VisitType`, abstract `Visit`, three visit subclasses, `Patient`, `Doctor`, driver.
- [`output/console_output.txt`](output/console_output.txt) - bill summary and department 2D totals.
- [`notes/Class_Diagram.md`](notes/Class_Diagram.md) - class diagram.
- [`notes/Wrong_Inheritance_Example.md`](notes/Wrong_Inheritance_Example.md) - a case where inheritance is wrong and composition is better.

## Tasks covered

1. `VisitType` enum and abstract `Visit.calculateBill()`.
2. `OutPatientVisit`, `InPatientVisit` (per-day), `EmergencyVisit` (surcharge); immutable validated visit id.
3. `Patient`/`Doctor` composed into `Visit`; overloaded `calculateBill()` / `calculateBill(double)` and overriding in subclasses.
4. Polymorphic bill-summary loop plus department-wise 2D monthly totals.
5. Wrong-inheritance example with the composition-based alternative.

## Run

```powershell
$set = "Day12\Set3_HospitalBilling"
Remove-Item -Recurse -Force "$set\out" -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force -Path "$set\out" | Out-Null
javac -d "$set\out" (Get-ChildItem "$set\src" -Recurse -Filter *.java | ForEach-Object { $_.FullName })
java -cp "$set\out" day12.set3.hospital.HospitalBillingApp
```
