import scalafx.collections.ObservableBuffer
import scala.reflect.ClassTag
import FoodCategory._

class FoodDatabase {
  private val foods = ObservableBuffer[FoodItem]()

  def addFood(food: FoodItem): Unit = foods += food
  def addAll(xs: Seq[FoodItem]): Unit = foods ++= xs
  def all: ObservableBuffer[FoodItem] = foods

  def searchFood(query: String): Seq[FoodItem] =
    foods.filter(_.name.toLowerCase.contains(query.toLowerCase))

  def filterByCategory(cat: FoodCategory): Seq[FoodItem] = cat match {
    case FRUIT     => findBy[Fruit]
    case VEGETABLE => findBy[Vegetable]
    case PROTEIN   => findBy[ProteinFood]
  }

  // === Generic programming example ===
  def findBy[T <: FoodItem : ClassTag]: Seq[T] =
    foods.collect { case t: T => t }
}
