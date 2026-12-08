# Mockito Note - Day 18 Set 2

## Wiring

```java
@ExtendWith(MockitoExtension.class)
class BookingServiceTest {
    @Mock BookingDao bookingDao;
    @Mock PaymentGateway paymentGateway;
    @InjectMocks BookingService bookingService;
}
```

`@Mock` creates fakes; `@InjectMocks` builds `BookingService` with them via its
constructor. `MockitoExtension` resets mocks between tests and, by default, fails
on unused (strict) stubs so tests stay honest.

## Stubbing the three paths

- **Success**: `when(bookingDao.availableSeats("SHOW-1")).thenReturn(10);`
- **Payment failure**: `doThrow(new PaymentGatewayException("card declined")).when(paymentGateway).charge(...)`
  (`doThrow` is used for `void` methods).
- **Database failure**: `doThrow(new PersistenceException("db down")).when(bookingDao).save(...)`

## Verification

| Tool | Use |
|---|---|
| `verify(dao).save(captor.capture())` | save happened and inspect the exact `Booking` |
| `verify(gateway, times(1)).charge(eq("U1"), amountCaptor.capture())` | charged once with the right amount |
| `verify(dao, never()).save(any())` | no persistence on payment failure / seat shortage |
| `verifyNoInteractions(bookingDao, paymentGateway)` | invalid input never reaches collaborators |
| `ArgumentCaptor` | inspect generated id/amount that the caller cannot precompute |

## Optional and stream methods

- Optional: `when(dao.findById("B1")).thenReturn(Optional.of(booking))` and
  `Optional.empty()` cover present/empty without nulls.
- Stream: `activeBookings` delegates `findByUser`, then filters `CONFIRMED` and
  sorts by show then id; the test feeds a mixed-status list and asserts the
  filtered, ordered result.

## Parameterised seat rule

The 1..6 seat rule is tested with `@ValueSource` (invalid counts) and
`@CsvSource` (available vs not available), keeping many cases compact.

## Coverage caveat

The service reaches 100% line/branch coverage through mocks, which proves the
**service logic**, not the DAO/gateway implementations. Those need integration or
contract tests against a real database/payment sandbox.
