case class Database(tables: List[Table]) {
  // TODO 3.0
  override def toString: String = tables.toString()

  // TODO 3.1
  def insert(tableName: String): Database = {
    Database(tables :+ Table(tableName, List.empty[Row]))
  }

  // TODO 3.2
  def update(tableName: String, newTable: Table): Database = {
    Database(tables.map(table => if (table.name == tableName) newTable else table))
  }

  // TODO 3.3
  def delete(tableName: String): Database = {
    Database(tables.filter(table => table.name != tableName))
  }

  // TODO 3.4
  def selectTables(tableNames: List[String]): Option[Database] = {
    Some(tableNames.foldLeft(Database(List.empty[Table]))((acc, name) => {
      val newTable = tables.find(table => table.name == name)
      if (newTable.isEmpty) return None
      else Database(acc.tables :+ newTable.get)
    }))
  }

  // TODO 3.5
  // Implement indexing here
  def apply(index: Int): Table = tables(index)
}
