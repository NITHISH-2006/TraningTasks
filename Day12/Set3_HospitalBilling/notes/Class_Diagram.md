# Class Diagram - Day 12 Set 3

```text
+-------------------+   +---------------------+   +---------------------+
| <<enum>>          |   | Patient (record)    |   | Doctor (record)     |
| VisitType         |   +---------------------+   +---------------------+
|-------------------|   | id, name            |   | id, name, department|
| OUTPATIENT        |   +---------------------+   +---------------------+
| INPATIENT         |
| EMERGENCY         |              ^                        ^
+-------------------+              |  HAS-A                 |  HAS-A
                                   |                        |
                    +-----------------------------------------------+
                    | <<abstract>> Visit                            |
                    +-----------------------------------------------+
                    | - visitId : String  (final, validated)        |
                    | - patient : Patient                           |
                    | - doctor  : Doctor                            |
                    | - type    : VisitType                         |
                    +-----------------------------------------------+
                    | + calculateBill() : double        <<abstract>>|
                    | + calculateBill(taxRate) : double    (overload)|
                    | + description() : String          <<abstract>>|
                    +-----------------------------------------------+
                                     ^
        +----------------------------+----------------------------+
        |                            |                            |
+-------------------+      +-------------------+      +-------------------+
| OutPatientVisit   |      | InPatientVisit    |      | EmergencyVisit    |
+-------------------+      +-------------------+      +-------------------+
| consultationFee,  |      | perDay, days,     |      | baseFee,          |
| medicineCost      |      | roomCharge        |      | surchargeRate     |
+-------------------+      +-------------------+      +-------------------+
```

Two `calculateBill` signatures show **overloading** (same class, different
parameters); the subclasses **override** `calculateBill()` and `description()`.
