# Class Diagram - Day 12 Set 2

```text
+-------------------+        +-------------------------------+
| <<enum>>          |        | <<abstract>> Vehicle          |
| VehicleType       |<------|-------------------------------|
|-------------------|        | - registrationNumber : String |
| CAR (2500)        |        | - type : VehicleType          |
| BIKE (800)        |        |-------------------------------|
| VAN (3500)        |        | + dailyRate() : double        |
+-------------------+        | + lateFee(int) : double  <<abstract>> |
                             | + description() : String <<abstract>> |
                             +-------------------------------+
                                        ^
             +--------------------------+--------------------------+
             |                          |                          |
        +---------+                +---------+                +---------+
        |  Car    |                |  Bike   |                |   Van   |
        +---------+                +---------+                +---------+
        | - seats |                | - cc    |                | - tonnes|
        +---------+                +---------+                +---------+
        implements Insurable                              implements Insurable

+---------------------------+
| <<interface>> Insurable   |
+---------------------------+
| + insurancePremium()      |
| + policyCover() default   |
+---------------------------+

+---------------------+        +---------------------------+
| Customer (record)   |        | Rental                    |
+---------------------+        +---------------------------+
| name, licenceNumber |<-------| - vehicle : Vehicle       |
+---------------------+        | - customer : Customer     |
                               | - daysUsed, lateDays      |
                               | + rentalAmount()          |
                               +---------------------------+
```

`RentalService` (billing) and `RentalPrinter` (output) replace the original God
class, applying the Single Responsibility Principle.
