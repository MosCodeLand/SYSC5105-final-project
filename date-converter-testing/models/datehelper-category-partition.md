# DateHelper Category-Partition Specification

## Scope

The unit under test is the entire `DateHelper` class:

- `DateFormats`
- Parsing and formatting methods
- Date arithmetic
- Clock-dependent methods
- Android date/time picker methods

Picker methods execute against the project’s in-memory Android stubs.  
Test JVM settings fix the locale to `en_US` and the time zone to UTC.

## Parameters, Categories and Choices

| Parameter     | Category              | Representative choices                                      |
|---------------|-----------------------|-------------------------------------------------------------|
| Date text     | Valid ISO             | `2024-02-29`, `2024-12-31`                                  |
| Date text     | Valid slash           | `29/02/2024`, `31/12/2024`                                  |
| Date text     | Invalid / incomplete  | `not-a-date`, empty string, `2024-02`                       |
| DateFormats   | Date-only             | `D_YYYYMMDD`, `S_DDMMYYYY`, `D_DDMMYYYY_N`                  |
| DateFormats   | Date and time         | `D_YYYYMMDDHHMMA`, `D_YYYYMMDDHHMMSSA`                      |
| DateFormats   | Time-only             | `HHMM`, `HHMMA`, `HHMMSS`                                   |
| Timestamp     | Calendar edges        | leap day, year end, Unix epoch, fixed midday                |
| Date pair     | Relationship          | same date, earlier-to-later, later-to-earlier               |
| Clock offset  | Relative day          | yesterday (`-1`), today (`0`), tomorrow (`1`)               |
| Date picker   | Callback option       | with time / without time                                    |
| Time picker   | Callback option       | shown / hidden; append / replace                            |
| EditText      | Prior content         | empty / existing date                                       |

## Constraints and Annotations

- `[single]` – Select one representative for each parameter used by a frame.
- `[error]` – Invalid text passed to `getDateOnly(String)` or `parseDate` returns the implementation’s fallback value `0` after the parse exception is caught.
- `[error]` – `getDateAndTime(String)` is expected to throw `IllegalArgumentException` (it passes a `String` to `SimpleDateFormat.format(Object)`).
- `[if date format is time-only]` – Use time-only patterns only with time formatting or difference operations, never as full-date input formats.
- `[if withTime]` – A date-picker callback constructs and shows the time picker; otherwise it writes only the selected date.
- `[if time view is hidden]` – The time callback must leave the `EditText` unchanged.
- `[if append]` – A shown time callback appends the selected time; otherwise it replaces the text.
- `[property fixed timestamp]` – Formatting assertions use explicit timestamps under UTC / en_US.
- `[property current clock]` – Clock methods are checked by shape or relationships, not by fixed dates.

## Test Frames

Each ID maps to a test method with the same `DHCP` identifier in `DateHelperCategoryPartitionTest`.

| ID     | Input / choices                                              | Expected behaviour                                      |
|--------|--------------------------------------------------------------|---------------------------------------------------------|
| DHCP1  | `parseDate("2024-02-29", D_YYYYMMDD)`                        | Leap-day epoch timestamp                                |
| DHCP2  | `getDateOnly("29/02/2024")`                                  | Leap-day epoch timestamp                                |
| DHCP3  | `getDateOnly(fixed leap-day timestamp)`                      | `29/02/2024`                                            |
| DHCP4  | `getDateAndTime(fixed 12:34 timestamp)`                      | `29/02/2024, 12:34 PM`                                  |
| DHCP5  | `getTimeOnly(fixed 12:34 timestamp)`                         | `12:34 PM`                                              |
| DHCP6  | `getDateAndTime(String)`                                     | `IllegalArgumentException`                              |
| DHCP7  | Invalid text → `getDateOnly(String)`                         | Fallback `0`                                            |
| DHCP8  | Invalid text → `parseDate`                                   | Fallback `0`                                            |
| DHCP9  | Recognised ISO text → `parseAnyDate`                         | Non-zero timestamp                                      |
| DHCP10 | Feb 29 → Mar 2, `getDaysBetweenTwoDate`                      | Signed result `-2`                                      |
| DHCP11 | Feb 29 10:00 → Mar 2 10:00, `getHoursBetweenTwoDate`         | Signed result `-48`                                     |
| DHCP12 | Same interval, `getMinutesBetweenTwoDates`                   | Signed result `-2880`                                   |
| DHCP13 | `getToday`, `getTodayWithTime`, `getTomorrow`                | Format shapes and consecutive dates                     |
| DHCP14 | `getDesiredFormat(DateFormats)` and `getDateFromDays(0)`     | Current-date format shapes                              |
| DHCP15 | `prettifyDate` long/string overloads (today & prior date)    | Each overload pair agrees                               |
| DHCP16 | Date picker, `withTime = false`                              | Chosen date written to `EditText`                       |
| DHCP17 | Date picker, `withTime = true`                               | Chosen date written and time-picker branch executes     |
| DHCP18 | Shown time picker, replace mode                              | Text replaced with selected time                        |
| DHCP19 | Shown time picker, append mode                               | Time appended to existing date                          |
| DHCP20 | Hidden time-picker view                                      | Existing text unchanged                                 |
| DHCP21 | Same-date day difference                                     | `0`                                                     |
| DHCP22 | Same-date minute difference                                  | `0`                                                     |

## Boundary and Edge Cases

- **Leap day** – DHCP1, DHCP2  
- **Malformed input** – DHCP7, DHCP8  
- **Signed differences & unit boundaries** – DHCP10–DHCP12  
- **Current-clock methods** – DHCP13–DHCP15  
- **Picker callback branches** – DHCP16–DHCP20  
- **Equal-date inputs** – DHCP21, DHCP22  

Pairwise rows additionally exercise leap day, year-end and mid-year values across ISO/slash input formats and ISO/slash/month-name output formats.