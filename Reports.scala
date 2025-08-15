object ReportGenerator {
  def topByCalories(db: FoodDatabase, n: Int): Seq[FoodItem] =
    db.all.sortBy(- _.calories).take(n)
}
