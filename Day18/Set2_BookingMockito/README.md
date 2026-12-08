# Day 18 Set 2 - Booking Service with Mockito

**Scenario:** A travel company wants to unit-test its booking service without a
database or real payment provider.

## Deliverables

- [`src/main/java/day18/set2/booking/`](src/main/java/day18/set2/booking/) - `BookingService`, `BookingDao`, `PaymentGateway`, `Booking`, exceptions.
- [`src/test/java/day18/set2/booking/BookingServiceTest.java`](src/test/java/day18/set2/booking/BookingServiceTest.java) - Mockito + JUnit 5 suite.
- [`notes/mockito_note.md`](notes/mockito_note.md) - stubbing/verification guide.
- [`output/test_run.txt`](output/test_run.txt), [`output/coverage_summary.txt`](output/coverage_summary.txt), [`output/coverage.csv`](output/coverage.csv) - run + coverage.

## Tasks covered

1. `BookingService` depends on `BookingDao` and `PaymentGateway`.
2. `@Mock`/`@InjectMocks`; success, payment-failure and database-failure stubbed with `when/thenReturn` and `thenThrow`/`doThrow`.
3. `verify`, `times`, `never`, `verifyNoInteractions` and `ArgumentCaptor`.
4. Optional-returning `findBooking` and stream-based `activeBookings` tested.
5. Parameterised seat-availability rule (`@ValueSource`, `@CsvSource`); JaCoCo coverage reported (100% of the service).

## Build, test & coverage

```powershell
$set = "Day18\Set2_BookingMockito"
mvn -f "$set\pom.xml" clean verify
# HTML report: target/site/jacoco/index.html
```
