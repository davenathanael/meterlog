# Meterlog

A Kotlin-based program used to parse, validate, and convert CSV-formatted NEM12 records into SQL insert statements for `meter_readings` table.

### See it in action

1. An example file is available in [resources/csv/valid.csv](./src/main/resources/csv/valid.csv), which is already part of the main program.
2. Run `main()` in `Main.kt`
3. See SQL insert statements printed in stdout.


#### Examples
##### Input
```
200,NEM1201009,E1E2,1,E1,N1,01009,kWh,30,20050610
300,20050301,0,0,0,0,0,0,0,0,0,0,0,0,0.461,0.810,0.568,1.234,1.353,1.507,1.344,1.773,0.848,1.271,0.895,1.327,1.013,1.793,0.988,0.985,0.876,0.555,0.760,0.938,0.566,0.512,0.970,0.760,0.731,0.615,0.886,0.531,0.774,0.712,0.598,0.670,0.587,0.657,0.345,0.231,A,,,20050310121004,20050310182204
```

##### Output
```
INSERT INTO METER_READINGS (ID, NMI, "timestamp", CONSUMPTION) VALUES ('a1a1c50e-0321-4e78-bfe2-778098cf01a9', 'NEM1201009', '2005-03-01T08:00:00', 0.0);
INSERT INTO METER_READINGS (ID, NMI, "timestamp", CONSUMPTION) VALUES ('93c30fd7-7831-4638-bdd2-c50c78b41b62', 'NEM1201009', '2005-03-01T08:30:00', 0.0);
INSERT INTO METER_READINGS (ID, NMI, "timestamp", CONSUMPTION) VALUES ('3e479611-d519-473a-966e-5bf0b7bbd60d', 'NEM1201009', '2005-03-01T09:00:00', 0.0);
INSERT INTO METER_READINGS (ID, NMI, "timestamp", CONSUMPTION) VALUES ('7f630789-34b6-4aff-927d-fa46a16a466c', 'NEM1201009', '2005-03-01T09:30:00', 0.0);
INSERT INTO METER_READINGS (ID, NMI, "timestamp", CONSUMPTION) VALUES ('0bac2e81-c851-4a2b-a3a5-1c7bd0a4c824', 'NEM1201009', '2005-03-01T10:00:00', 0.0);
INSERT INTO METER_READINGS (ID, NMI, "timestamp", CONSUMPTION) VALUES ('29c5892d-b073-4d13-a928-9944fe038e93', 'NEM1201009', '2005-03-01T10:30:00', 0.0);
...
```

### Rationales

This program uses Kotlin mainly because it is listed as the tech stack of Flo (personally I have never written Kotlin before, except some small examples in Exercism). Familiarity in Java certainly helps, but Kotlin is quite pleasant to pick up.

Exposed is used as the main/most popular way to interface with databases, alongside with JDBC and H2. For similar reason, PostgreSQL would be the better choice, but I decided to use H2 (in-mem) because it will not require any infrastructure setup.
Exposed is still used instead of hand-wrangling strings to make insert statements (even though it is possible), so that this program can reflect more real-world usage (no one hand-format SQL statements), besides the obvious safety against SQL injections.

The code is split up as such:

1. `Main.kt`: _glue_ of the program, holds state (opening/closing CSV file, DB connection, print to stdout), orchestrates calls to functions
2. `Sql.kt`: first _infrastructure` part of the code besides `Main`. Infrastructure as in it depends on external entities, in this case, SQL via Exposed and a concrete SQL table definition. Conversions from other types to those responsible for SQL-related actions are defined here.
3. `meter/DateTime.kt`: simple date-time related _utilities_, specifically related to NEM12. Have simple unit tests in `tests/meter/DateTimeTest.kt`
4. `meter/NEM12.kt`: simple types and pure functions. Doesn't assume that the NEM12 records are from file, HTTP, or in-memory buffers. Contains pure function that parses, converts, or validates values, in the context of NEM12 records. Make use of sealed class as product type to represent different NEM12 record types.
5. `meter/Meter.kt`: a _higher_ level of domain object that represents meter readings closer to `meter_readings` table, although it does not have any relation to the table itself or any DB implementations.

The code is organized that way to make transitions/integrations easier, e.g. make this part of an actual web-service, or a CLI, or a Kotlin-based desktop app. As the _core_ is pure and unassuming, it can be wired to different places easily. 

### Room for improvements

#### Web/HTTP-based input

To receive CSV input from an HTTP endpoint or web UI. This would be much closer to real-world usage as I would assume this action would be done
as part of a service or scripts.

#### Stricter parser and validation

To conform with the NEM12 spec fully, return all validation errors and/or missing data.

For example: missing records (no `100`, no `300` after `200`s, etc.), proper enumerations for flags/codes. 

#### Proper use of PostgreSQL features

To use `BULK INSERT` statements instead of `INSERT ... VALUES (val1), (val2), ...;` even with transactions for each batch.
To use `NUMERIC` datatype that can receive numeric value with unspecified `precision` and `scale` values (personally I could not find if NEM12 have any specification of the IntervalValue decimal on `300` records).

#### Use connection pooling

For example, HikariCP. Part of any enterprise-grade application that uses databases extensively.

#### Snapshot-testing

For parser outputs, nested data structures, or basically any values or functions that produces values to be tested (in contrast with tests that asserts behaviors/whether certain methods are being called).

Snapshot testing (more specifically, inline snapshot testing, for example with [expekt](https://github.com/NyuB/expekt-test)) can help to show "expected values" as documentation/examples, saves typing, and relatively easier to setup. 

Readings:
- https://blog.janestreet.com/the-joy-of-expect-tests/
- https://tigerbeetle.com/blog/2024-05-14-snapshot-testing-for-the-masses/
- https://ianthehenry.com/posts/my-kind-of-repl/