import scalafx.beans.property.*

trait Displayable {
  def displayInfo(): String
}

abstract class FoodItem(
  val name: String,
  val calories: Int,
  val protein: Double,
  val carbs: Double,
  val fats: Double,
  val category: FoodCategory.Value
) extends Displayable

class Fruit(name: String, calories: Int, protein: Double, carbs: Double, fats: Double, val vitaminC: Double)
  extends FoodItem(name, calories, protein, carbs, fats, FoodCategory.FRUIT) {
  override def displayInfo(): String =
    s"$name - $calories kcal | P:$protein g C:$carbs g F:$fats g | Vitamin C: $vitaminC mg"
}

class Vegetable(name: String, calories: Int, protein: Double, carbs: Double, fats: Double, val fiber: Double)
  extends FoodItem(name, calories, protein, carbs, fats, FoodCategory.VEGETABLE) {
  override def displayInfo(): String =
    s"$name - $calories kcal | P:$protein g C:$carbs g F:$fats g | Fiber: $fiber g"
}

class ProteinFood(name: String, calories: Int, protein: Double, carbs: Double, fats: Double, val iron: Double)
  extends FoodItem(name, calories, protein, carbs, fats, FoodCategory.PROTEIN) {
  override def displayInfo(): String =
    s"$name - $calories kcal | P:$protein g C:$carbs g F:$fats g | Iron: $iron mg"
}

object FoodCategory extends Enumeration {
  type FoodCategory = Value
  val FRUIT, VEGETABLE, PROTEIN = Value
}
