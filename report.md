# Report: Medications Warehouse

- Student: Abdulvadud Akhmadkhanov
- Course: EPAM Java Fundamentals, SE122, course project
- Subject area: Medications Warehouse

## Stage 1. Task clarification

The task is a console app that searches products in a warehouse. My subject area is medications. The data is read from text files, the user types commands, and the app should be able to:

- show the app name, version, date, my name and email and the menu on start
- search by different parameters
- list all products sorted in a chosen order
- say when nothing is found
- handle wrong input and broken files without crashing
- exit with a command

Plan: I followed the stages from the course guide. First the analysis and use cases, then the layers one by one (entity, DAO, service, controller, view, startup), writing tests for each layer before moving to the next one.

## Stage 2. Analysis

Every medication has an id, name, active ingredient, manufacturer and country, price, quantity in stock, expiry date, whether it needs a prescription, and how it must be stored (room, fridge, frozen).

There are 4 categories and each has its own fields:

- tablets: dosage in mg, tablets per pack, coated or not
- syrups: volume in ml, concentration, flavor
- injections: volume in ml, ampoules per pack, route (IV/IM/SC)
- ointments: weight in g, concentration in %

Syrups and injections both have a volume, so I made a `VolumeMeasured` interface for them. This way one `volume=` search works for both.

For a warehouse, expiry dates and low stock are important, so I added commands for them too.

## Stage 3. Use cases

The user is a warehouse worker. They can:

1. look at the menu (`help`)
2. list one category or everything, sorted (`list tablets sort=price order=desc`)
3. search by several parameters (`find all ingredient=paracetamol price=;5`)
4. see all details of one medication (`show INJ-002`)
5. see expired and soon expiring medications (`expired`, `expiring days=60`)
6. see what needs to be reordered (`lowstock threshold=10`)
7. see totals per category (`stats`)
8. run a list of commands from a file (`--batch commands.txt`)
9. make a mistake and get a clear message, the app keeps working
10. exit (`exit`)

## Stage 4. Search for solutions

I used a layered architecture: view -> controller -> service -> DAO -> files. Entities are used by all layers. Each layer knows only the interfaces of the layer below it, so I can change one layer without touching the others. In the tests I replace the lower layer with a simple stub.

Main decisions:

- Constructor injection instead of a separate factory class for every layer. Everything is put together in one place (`PropertiesConfig`) and stored in a generic `ApplicationContext`.
- Class names of the service, controller and view are written in `app.properties` and created with reflection.
- Entities use a self type (`Medication<SELF extends Medication<SELF>>`), so setters can be chained in any order (Version 2 from the course).
- Search parameters are small objects (records) that check one condition. A `SearchCriteria` is a set of them. Adding a new parameter does not change the DAO.
- CSV reading uses Template Method: the base class handles the file, header, comments and errors, and each category class reads only its own columns. Columns are found by header name.
- Optional caching of files with a decorator (`CachingSource`).
- Commands in the controller use the Command pattern. The help menu is built from the list of commands.
- Checked exceptions between layers: `DaoException` -> `ServiceException` -> error message for the user.

## Stage 5. Development

**Entity.** Abstract `Medication` class with `Tablet`, `Syrup`, `Injection`, `Ointment`. `Manufacturer` is a separate class. The classes follow JavaBeans rules, setters validate values. Some calculated values like price per tablet. Tests check validation, equals/hashCode and serialization.

**DAO.** One CSV file per category, 41 medications in total. `MedicationDao` has `find(criteria)` and `findAll()`. If a file has a mistake, the error says the file, the line and what is wrong, for example `Invalid data in 'tablets.csv', line 5: column 'price': 'abc' is not a decimal number`. `DaoProvider` keeps one DAO per category instead of a static factory. I tested many broken files and a missing file.

**Service.** `MedicationService` does the search (one or all categories), sorting, expired and expiring medications, low stock and statistics. The current date comes from a `Clock`, so I can test expiry with a fixed date. Sorting has a tie-break by id so the output is always in the same order.

**Controller.** Requests look like `command [category] key=value ...`. Every argument is parsed and validated by a parser object, and a wrong value gets a message that says what is wrong and how to fix it. With `all`, a parameter that belongs only to some categories limits the search to them. If a command name is mistyped, the app suggests the closest one. The controller never throws, every problem becomes an error response.

**View.** `ConsoleView` for typing commands and `BatchView` for running a file. The view checks the input before sending it (length, quotes, etc.). Views get their input and output through the constructor, so I could test them with in-memory streams.

**Startup.** Reads `app.properties`, creates the layers, sets up logging to a file. Wrong arguments, a wrong config or an unexpected error each print a short message and exit with a different code. If one data file is broken, only that category stops working.
