# Day 13 Set 1 - Customer Master De-duplication

**Scenario:** A CRM team receives customer records from three channels and must
remove duplicates reliably.

## Deliverables

- [`src/day13/set1/crm/`](src/day13/set1/crm/) - `Customer`, `CustomerRecord`, `StringUtils`, `Notifier` (default + static), `EmailNotifier`, `SmsNotifier`, `Auditable` (marker), `CustomerFormatter` (functional), driver.
- [`output/console_output.txt`](output/console_output.txt) - duplicates removed, string demos, `==` vs `equals()`.
- [`notes/equals_hashcode_contract.md`](notes/equals_hashcode_contract.md) - the equals/hashCode contract.

## Tasks covered

1. `Customer` with `equals`/`hashCode`/`toString` on normalised email; `HashSet` proves de-duplication.
2. Same value object as `CustomerRecord`; generated methods compared with the handwritten version.
3. `trim`, case-normalise, name split, phone masking; immutability and constant-pool `==` vs `equals()`.
4. `Notifier` with a default method and a static factory, implemented by `EmailNotifier` and `SmsNotifier`.
5. A marker interface (`Auditable`) and a functional interface (`CustomerFormatter`) with one use each.

## Run

```powershell
$set = "Day13\Set1_CustomerDedup"
Remove-Item -Recurse -Force "$set\out" -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force -Path "$set\out" | Out-Null
javac -d "$set\out" (Get-ChildItem "$set\src" -Recurse -Filter *.java | ForEach-Object { $_.FullName })
java -cp "$set\out" day13.set1.crm.CustomerDedupApp
```
