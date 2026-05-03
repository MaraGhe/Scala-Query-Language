object Queries {
  def query_1(db: Database, ageLimit: Int, cities: List[String]): Option[Table] = {
    Some(Table("Customers", db.tables.find(_.name == "Customers").head.data.filter(row =>
      row.getOrElse("age", "1000").toInt > ageLimit &&
        cities.contains(row.getOrElse("city", ""))
    )).sort("id")
    )
  }

  def query_2(db: Database, date: String, employeeID: Int): Option[Table] = {
    Some(Table("Orders", db.tables.find(_.name == "Orders").head.data.filter(row =>
      row.getOrElse("date", "") > date &&
        row.getOrElse("employee_id", "").toInt != employeeID
    )).select(List("order_id", "cost")).sort("cost", false)
    )
  }

  def query_3(db: Database, minCost: Int): Option[Table] = {
    for {
      customers <- db.tables.find(_.name == "Customers")
      orders <- db.tables.find(_.name == "Orders")
    } yield Table("Customer Orders",
      orders.data.filter(row => row.getOrElse("cost", "0").toInt > minCost).flatMap { order =>
        customers.data.find(c => c.getOrElse("id", "") == order.getOrElse("customer_id", "")).map { c =>
          Map(
            "order_id" -> order.getOrElse("order_id", ""),
            "employee_id" -> order.getOrElse("employee_id", ""),
            "cost" -> order.getOrElse("cost", "")
          )}}
    ).sort("employee_id")
  }
}
