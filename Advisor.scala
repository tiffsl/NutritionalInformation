object NutritionAdvisor {
  // Recommend top items by closest to per-meal target calories and preference
  def recommend(user: User, db: FoodDatabase): Seq[FoodItem] = {
    val perMealTarget = user.dailyCalories / 3.0
    val candidates = user.pref match {
      case DietPreference.HighProtein => db.all.sortBy{
        case f => -f.protein
      }
      case DietPreference.LowCarb     => db.all.sortBy{
        case f => f.carbs
      }
      case DietPreference.Vegetarian  => db.findBy[Vegetable] ++ db.findBy[Fruit]
      case DietPreference.None        => db.all
    }
    candidates.sortBy(f => Math.abs(f.calories - perMealTarget)).take(5)
  }
}
