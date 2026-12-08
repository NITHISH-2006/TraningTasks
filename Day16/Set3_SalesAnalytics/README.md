# Day 16 Set 3 - Sales Analytics (Stream API)

**Scenario:** An analytics team summarizes 10,000 orders for a revenue dashboard.

## Deliverables

- [`src/day16/set3/sales/`](src/day16/set3/sales/) - `Order`, `Summary`, custom collector, driver.
- [`data/orders.csv`](data/orders.csv) - 10,000 generated orders (created on first run).
- [`output/console_output.txt`](output/console_output.txt) - all aggregations and the parallel race demo.
- [`notes/streams_note.md`](notes/streams_note.md) - collector recipes and pitfalls.

## Tasks covered

1. Grouping/counting/summing/averaging, top-N products, 2D region+category, `TreeMap` results for sorted reports.
2. `filter -> map -> flatMap` pipeline and single-pass aggregation (`teeing`, grouped collectors).
3. Custom `Collector.of` producing count/sum/min/max/average in one pass.
4. `forEach` with a shared `ArrayList` under `parallelStream` losing elements, versus a safe `collect`.

## Run

```powershell
$set = "Day16\Set3_SalesAnalytics"
Remove-Item -Recurse -Force "$set\out" -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force -Path "$set\out" | Out-Null
javac -d "$set\out" (Get-ChildItem "$set\src" -Recurse -Filter *.java | ForEach-Object { $_.FullName })
java -cp "$set\out" day16.set3.sales.SalesAnalyticsApp "$set"
```
