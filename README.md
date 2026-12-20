# Medications Warehouse

Console app in Java 17 for searching medications in a warehouse. My course project for EPAM Java Fundamentals (SE122). The report is in [report.md](report.md).

The inventory is stored in CSV files (one file per category: tablets, syrups, injections, ointments) in `src/main/resources/data/`.

## How to run

You need JDK 17 and Maven.

```
mvn clean package
java -jar target/medications-warehouse-1.0.0.jar
```

To run commands from a file instead of typing them:

```
java -jar target/medications-warehouse-1.0.0.jar --batch commands-demo.txt
```

## Commands

```
help                      show the menu
list [category|all]       list medications, e.g. list syrups sort=price order=desc
find <category|all> ...   search by parameters
show <id>                 details of one medication
expired                   expired medications
expiring [days=30]        medications that expire soon
lowstock [threshold=10]   medications that are running out
stats                     totals per category
params [category]         which search parameters exist
exit
```

Some examples:

```
find all ingredient=paracetamol sort=price
find tablets dosage=100;500 coated=yes rx=yes
find all volume=50;200
show INJ-001
```

Ranges are written as `min;max`, `min;` or `;max`.

## Structure

Packages under `com.epam.medwarehouse`: `entity`, `dao`, `service`, `controller`, `view`, `startup`. Each layer only uses interfaces of the layer below. Implementations are set in `app.properties` and created with reflection. Logs go to `logs/medwarehouse.log`.
