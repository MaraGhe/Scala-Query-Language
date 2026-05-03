type Row = Map[String, String]
type Tabular = List[Row]

case class Table (tableName: String, tableData: Tabular) {
  
  // TODO 1.0
  def data: Tabular = tableData
  def header: List[String] = tableData.head.keys.toList
  def name: String = tableName


  // TODO 1.1
  override def toString: String = {
    val str = new StringBuilder();

    str.append(header.mkString(","));
    str.append("\n")

    for (row <- data) {
      val rowValues = header.map(col => row(col))
      str.append(rowValues.mkString(","))
      str.append("\n")
    }
    str.toString().trim()
  }

  // TODO 1.3
  def insert(row: Row): Table = {
    if (data.contains(row)) this
    else Table(name, data :+ row)
  }

  // TODO 1.4
  def delete(row: Row): Table =
    Table(name, data.foldRight(List[Row]())((r, list) =>
    if (r != row) r :: list
    else list
  ))

  // TODO 1.5
  def sort(column: String, ascending: Boolean = true): Table = {
    val sortData = if (ascending) data.sortBy(row => row(column))
    else data.sortBy(row => row(column)).reverse
    Table(name, sortData)
  }

  // TODO 1.6
  def select(columns: List[String]): Table = Table(name, data.map {
    row => row.filter((col, value) => columns.contains(col))
  })

  // TODO 1.7
  // Construiti headerele noi concatenand numele tabelei la headere
  def cartesianProduct(otherTable: Table): Table = {
    val newRows1 = data.map(row => row.map {
      case (col, value) => (name + "." + col, value)
    })
    val newRows2 = otherTable.data.map(row => row.map {
      case (col, value) => (otherTable.name + "." + col, value)
    })

    val newR = newRows1.flatMap {row1 => newRows2.map(row2 => row1 ++ row2) }
    Table(name + " x " + otherTable.name, newR)
  }
  
  // TODO 1.8
  def join(other: Table)(col1: String, col2: String): Table = {
    if (this == null || other == null) {
      throw new Exception("Nonexistent table")
    }
    if (this.data.isEmpty) other
    else if (other.data.isEmpty) this

    else {
      // common rows
      val commonRows = data.map { row1 =>
        val content1 = row1.getOrElse(col1, "")
        val row2Opt = other.data.find(row => row.getOrElse(col2, "") == content1)
        val row2 = row2Opt.getOrElse(Map.empty[String, String])


        if (row2.nonEmpty) {
          val commonRow = row1 ++ (row2 - col2).map((key, value2) =>
            val value1 = row1.getOrElse(key, "")
            if (value1 != "" && value1 != value2) key -> (value1 + ";" + value2)
            else key -> value2
          )
          commonRow
        } else null
      }

      // table 1 exclusives
      val table1Rows = data.filterNot(row1 =>
        other.data.exists(row2 => row2.getOrElse(col2, "") == row1.getOrElse(col1, ""))
      ).map { row1 =>
        val content1 = row1.getOrElse(col1, "")
        val cols = other.data.head.keys.map(key => key -> row1.getOrElse(key, "")).toMap

        (row1 ++ cols) - col2 - col1 + (col1 -> content1)
      }

      // table 2 exclusives
      val table2Rows = other.data.filterNot(row2 =>
        data.exists(row1 => row1.getOrElse(col1, "") == row2.getOrElse(col2, ""))
      ).map { row2 =>
        val content2 = row2.getOrElse(col2, "")
        val cols = data.head.keys.map(key => key -> row2.getOrElse(key, "")).toMap

        (row2 ++ cols) - col2 - col1 + (col1 -> content2)
      }

      val t = Table(name + " + " + other.name, (commonRows ++ table1Rows ++ table2Rows).filter(row => row != null))
      t
    }
  }

  // TODO 2.3
  def filter(f: FilterCond): Table = Table(name, data.filter(row => f.eval(row).get))
  
  // TODO 2.4
  def update(f: FilterCond, updates: Map[String, String]): Table =
    Table(name, data.map { row =>
      if (f.eval(row).get)
        row.map((key, value) => key -> updates.getOrElse(key, row(key)))
      else row
    })

  // TODO 3.5
  // Implement indexing
  def apply(index: Int): Row = data(index)

}

object Table {
  // TODO 1.2
  def fromCSV(csv: String): Table = {
    val lines = csv.split('\n').toList
    val headers = lines.head.split(",")
    val rows = lines.tail.map(line =>
      val values = line.split(",")
      headers.zip(values).toMap
    )
    Table("CSV", rows)
  }

  // TODO 1.9
  def apply(name: String, s: String): Table = {
    val table = fromCSV(s)
    Table(name, table.data)
  }
}