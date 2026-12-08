# Class Diagram - Day 12 Set 1

```text
                +-------------------+
                |   <<enum>>        |
                |   PolicyStatus    |
                +-------------------+
                | DRAFT             |
                | ACTIVE            |
                | LAPSED            |
                | CANCELLED         |
                +-------------------+

                +-----------------------------+
                | <<abstract>>  Policy        |
                +-----------------------------+
                | - policyNumber : String     |
                | - holderName   : String     |
                | - status       : PolicyStatus|
                +-----------------------------+
                | + policyNumber()            |
                | + holderName()              |
                | + status() / setStatus()    |
                | + calculatePremium() : double  <<abstract>> |
                | + product() : String           <<abstract>> |
                +-----------------------------+
                            ^
        +-------------------+-------------------+-------------------+
        |                   |                   |                   |
+-----------------+ +-----------------+ +-----------------+ +-----------------+
| MotorPolicy     | | HealthPolicy    | | TravelPolicy    | | HomePolicy      |
+-----------------+ +-----------------+ +-----------------+ +-----------------+
| - basePremium   | | - basePremium   | | - dailyRate     | | - propertyValue |
| - vehicleAge    | | - memberAge     | | - tripDays      | | - riskFactor    |
| - engineCc      | | - familySize    | | - travellers    | +-----------------+
+-----------------+ +-----------------+ | - zone          |
                                         +-----------------+
```

`InsuranceApp` holds a `Policy[]` and calls `calculatePremium()` polymorphically. Premium collection is modelled with a `double[][]` (region x month) and a jagged `double[][]` (variable branches per region).
