import scalafx.application.JFXApp3
import scalafx.scene.Scene

object NutritionalInfoDBApp extends JFXApp3 {
  override def start(): Unit = {
    val db = new FoodDatabase
    // Seed with some items
    db.addAll(Seq(
      new Fruit("Apple", 52, 0.3, 14, 0.2, 8.4),
      new Vegetable("Carrot", 41, 0.9, 10, 0.2, 2.8),
      new ProteinFood("Chicken Breast", 165, 31, 0, 3.6, 1.0),
      new Fruit("Banana", 96, 1.3, 27, 0.3, 10.3),
      new ProteinFood("Tofu", 76, 8.0, 1.9, 4.8, 5.4)
    ))

    val users = new UserManager
    val controller = new GUIController(db, users)

    stage = new JFXApp3.PrimaryStage {
      title = "Nutritional Information Database"
      scene = new Scene(820, 620) {
        root = controller.root
      }
    }
  }
}
