# Day 12 - Arrays, Enums and Object-Oriented Programming

Topics: arrays (1D, 2D, jagged) · enum · classes and objects · encapsulation ·
inheritance and polymorphism · abstract classes and interfaces · composition.

All sets use the Java 25 standard library only and live under a package structure
(`day12.setN.<domain>`).

| Set | Folder | Focus | Key Deliverables |
|---|---|---|---|
| 1 | `Set1_InsurancePolicy/` | Enum, abstract `Policy`, 4 subclasses, runtime polymorphism, 2D/jagged arrays, OCP | `src/`, `output/console_output.txt`, `notes/Class_Diagram.md`, `notes/OCP_Note.md` |
| 2 | `Set2_VehicleRental/` | Enum with rate, abstract `Vehicle`, `Insurable` interface, composition, God-class refactor | `src/`, `output/console_output.txt`, `notes/Class_Diagram.md`, `notes/Composition_vs_Inheritance.md` |
| 3 | `Set3_HospitalBilling/` | Immutable visit id, overloading vs overriding, composition, department 2D totals | `src/`, `output/console_output.txt`, `notes/Class_Diagram.md`, `notes/Wrong_Inheritance_Example.md` |

Run one set from the repository root:

```powershell
$set = "Day12\Set1_InsurancePolicy"
New-Item -ItemType Directory -Force -Path "$set\out" | Out-Null
javac -d "$set\out" (Get-ChildItem "$set\src" -Recurse -Filter *.java | ForEach-Object { $_.FullName })
java -cp "$set\out" day12.set1.policy.InsuranceApp
```

Requires JDK 17+ (verified with Temurin 25.0.5).
