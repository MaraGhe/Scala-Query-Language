import scala.language.implicitConversions

trait FilterCond {
  def eval(r: Row): Option[Boolean]

  // TODO 2.2
  def ===(other: FilterCond): FilterCond = Equal(this, other)
  def &&(other: FilterCond): FilterCond = And(this, other)
  def ||(other: FilterCond): FilterCond = Or(this, other)
  def unary_! : FilterCond = Not(this)
}

case class Field(colName: String, predicate: String => Boolean) extends FilterCond {
  override def eval(r: Row): Option[Boolean] =  Some(predicate(r(colName)))
}

case class Compound(op: (Boolean, Boolean) => Boolean, conditions: List[FilterCond]) extends FilterCond {
  override def eval(r: Row): Option[Boolean] = Some(conditions.flatMap(f => f.eval(r)).reduce(op))
}

case class Not(f: FilterCond) extends FilterCond {
  override def eval(r: Row): Option[Boolean] = f.eval(r).map(bool => !bool)
}

def And(f1: FilterCond, f2: FilterCond): FilterCond =
  Compound((b1, b2) => b1 && b2, List(f1, f2))
def Or(f1: FilterCond, f2: FilterCond): FilterCond =
  Compound((b1, b2) => b1 || b2, List(f1, f2))
def Equal(f1: FilterCond, f2: FilterCond): FilterCond =
  Compound((b1, b2) => b1 == b2, List(f1, f2))

case class Any(fs: List[FilterCond]) extends FilterCond {
  override def eval(r: Row): Option[Boolean] = {
    Some(fs.map(f => f.eval(r)).contains(Some(true)))
  }
}

case class All(fs: List[FilterCond]) extends FilterCond {
  override def eval(r: Row): Option[Boolean] = {
    Some(!fs.map(f => f.eval(r)).contains(Some(false)))
  }
}