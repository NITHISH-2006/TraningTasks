# Day 13 Set 2 - Invoice Text Formatter

**Scenario:** A finance team needs plain-text invoices generated for thousands
of orders.

## Deliverables

- [`src/day13/set2/invoice/`](src/day13/set2/invoice/) - `InvoiceLine`, abstract `Invoice`, `RetailInvoice`, `CorporateInvoice`, `CurrencyFormatter`, driver.
- [`output/console_output.txt`](output/console_output.txt) - concatenation vs builder vs buffer timing table, aligned invoice, text-block template.
- [`notes/timing_note.md`](notes/timing_note.md) - why the timings differ.

## Tasks covered

1. Build 1,000 line items with `String` concatenation, `StringBuilder` and `StringBuffer`; time each.
2. Format with `String.format`, a text block template and aligned columns with a currency indicator.
3. `toString` overridden on `Invoice` and `InvoiceLine`; logging usage shown.
4. `static` invoice counter, `static` initialiser block and `final` tax rate; `final` on variable, method and class.
5. `instanceof` pattern matching prints retail vs corporate formats.

## Run

```powershell
$set = "Day13\Set2_InvoiceFormatter"
Remove-Item -Recurse -Force "$set\out" -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force -Path "$set\out" | Out-Null
javac -d "$set\out" (Get-ChildItem "$set\src" -Recurse -Filter *.java | ForEach-Object { $_.FullName })
java -cp "$set\out" day13.set2.invoice.InvoiceFormatterApp
```
