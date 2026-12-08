# Day 12 Set 1 - Insurance Policy Hierarchy

**Scenario:** An insurer sells motor, health and travel policies (plus a new
Home product), each with its own premium formula but a common reporting
interface.

## Deliverables

- [`src/day12/set1/policy/`](src/day12/set1/policy/) - `PolicyStatus` enum, abstract `Policy`, `MotorPolicy`, `HealthPolicy`, `TravelPolicy`, `HomePolicy` and the driver.
- [`output/console_output.txt`](output/console_output.txt) - premiums for eight policies, region 2D totals and jagged branch totals.
- [`notes/Class_Diagram.md`](notes/Class_Diagram.md) - class diagram.
- [`notes/OCP_Note.md`](notes/OCP_Note.md) - how adding `HomePolicy` follows the open/closed principle.

## Tasks covered

1. `PolicyStatus` enum (`DRAFT`, `ACTIVE`, `LAPSED`, `CANCELLED`) used in the model.
2. Abstract `Policy.calculatePremium()`, three concrete subclasses and validated policy number.
3. Eight policies in a `Policy[]`, priced in one polymorphic loop.
4. 2D region x month array plus a jagged branch array, with totals.
5. `HomePolicy` added with no changes to existing classes (OCP).

## Run

```powershell
$set = "Day12\Set1_InsurancePolicy"
Remove-Item -Recurse -Force "$set\out" -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force -Path "$set\out" | Out-Null
javac -d "$set\out" (Get-ChildItem "$set\src" -Recurse -Filter *.java | ForEach-Object { $_.FullName })
java -cp "$set\out" day12.set1.policy.InsuranceApp
```
