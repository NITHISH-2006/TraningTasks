# Day 14 Set 2 - Retail Inventory Manager

**Scenario:** A retailer maintains stock by SKU and needs fast look-ups, ordering
and reorder alerts.

## Deliverables

- [`src/day14/set2/inventory/`](src/day14/set2/inventory/) - `Category`, `Product` (Comparable), `Supplier`, `Identifiable`, `Repository<T>`, `StockMovement`, driver.
- [`output/console_output.txt`](output/console_output.txt) - CRUD, low-stock list, three sorts, activity log and autoboxing demo.
- [`notes/collection_choices.md`](notes/collection_choices.md) - the collection chosen for each requirement.

## Tasks covered

1. `HashMap` keyed by SKU with add, update, remove and low-stock listing.
2. Sorted by category, stock desc, name via `Comparable` + `Comparator` (plus a price Comparator).
3. `ArrayDeque` recent-activity log of the last 10 movements.
4. Bounded generic `Repository<T extends Identifiable>` used for `Product` and `Supplier`.
5. Autoboxing, the Integer cache and the `==` vs `equals()` trap.

## Run

```powershell
$set = "Day14\Set2_RetailInventory"
Remove-Item -Recurse -Force "$set\out" -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force -Path "$set\out" | Out-Null
javac -d "$set\out" (Get-ChildItem "$set\src" -Recurse -Filter *.java | ForEach-Object { $_.FullName })
java -cp "$set\out" day14.set2.inventory.InventoryApp
```
