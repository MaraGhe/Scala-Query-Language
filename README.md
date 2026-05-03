# Scala Query Language

*Author:* Gheorghe Mara, Politehnica University of Bucharest

This project implements a basic Query Language inspired by SQL, using a custom database. It supports operations on individual tables, interactions between multiple tables and data filtering

*All testing files (in the `test` folder) were implemented by the Programming Paradigms team at the university*

---

## 1. Table Representation
A table is represented by a name and a collection of data.
*   Row: `Map[String, String]` 
*   Tabular: `List[Row]`

### Table Class Methods
*   **`toString`**: Returns the table in CSV format.
*   **`fromCSV`**: Returns a `Table` object from a CSV string.
*   **`insert(row: Row)`**: Adds a new row to the existing table.
*   **`delete(row: Row)`**: Removes all rows that are identical to the provided row.
*   **`sort(column, ascending)`**: Sorts the table based on a specific column.
*   **`select(columns)`**: Returns a table with only the specified columns.
*   **`cartesianProduct(other)`**: Returns the cartesian product of two tables.
*   **`join(other)(col1, col2)`**: Performs a full Outer Join.
*   **`apply(name, s)`**: Companion object method to initialize a table from a raw string.
*   **`apply(index)`**: Allows access to a row with a specific index.

---

## 2. Table Filters 
Filtering logic is implemented using an abstract data type (ADT) via the `FilterCond` trait. This allows for the construction of complex queries:

| Component | Description |
| :--- | :--- |
| **Field** | Checks if a column value satisfies a specific predicate. |
| **Compound** | Combines multiple conditions using a custom boolean operator. |
| **Not / !** | Negates a filtering condition. |
| **And / &&** | Logical conjunction of two conditions. |
| **Or / \|\|** | Logical disjunction of two conditions. |
| **Equal / ==** | Checks if two filter evaluations produce the same result. |
| **Any / All** | Satisfied if at least one (Any) or all (All) conditions in a list are true. |

### Filter Operations
*   **`filter(f: FilterCond)`**: Returns a new table containing only rows that satisfy the condition.
*   **`update(f: FilterCond, updates: Map)`**: Modifies specific values in all rows matching the filter.

---

## 3. Database Management
The `Database` class manages a collection of `Table` objects.

*   **`insert(tableName)`**: Adds a new empty table, if it doesn't already exist.
*   **`update(tableName, newTable)`**: Replaces an existing table with a modified version, if it exists in the database.
*   **`delete(tableName)`**: Removes a table from the database, if it exists.
*   **`selectTables(names)`**: Extracts a subset of tables by name, if they exist.
*   **`apply(index)`**: Allows accessing a table with a specific index.

---

## 4. Complex Queries
Relevant examples of one-liners for backend programming, meant to test the implemented query language:
1.  **Query 1**: Filters customers over a certain age age and from a list of cities; ordered by ID.
2.  **Query 2**: Retrieves orders after a specific date, excluding a certain employee, showing only ID and Cost; ordered by cost descending.
3.  **Query 3**: Finds orders above a specific cost threshold, returning the order and employee ID and the cost; ordered by employee ID.

---

## Testing
The project uses **Scalatest** and **Scalactic** for unit testing.

To run the test suite, navigate to the project root and execute:
```bash
sbt test
```