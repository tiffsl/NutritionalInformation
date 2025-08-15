enum ActivityLevel(val factor: Double) {
  case Sedentary extends ActivityLevel(1.2)
  case Light     extends ActivityLevel(1.375)
  case Moderate  extends ActivityLevel(1.55)
  case Active    extends ActivityLevel(1.725)
}

enum DietPreference {
  case None, HighProtein, LowCarb, Vegetarian
}

case class User(name: String, age: Int, activity: ActivityLevel, pref: DietPreference) {
  // Very simple calorie goal (mock): base 2000 * activity factor, minus age adjustment
  def dailyCalories: Int = Math.max(1200, (2000 * activity.factor - (age - 18) * 5).toInt)
}

class UserManager {
  private var users: Map[String, User] = Map.empty
  def add(u: User): Unit = users += (u.name -> u)
  def get(name: String): Option[User] = users.get(name)
  def all: Seq[User] = users.values.toSeq
}
