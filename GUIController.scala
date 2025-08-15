import scalafx.scene.Scene
import scalafx.scene.control.*
import scalafx.scene.layout.*
import scalafx.collections.ObservableBuffer
import scalafx.geometry.Insets
import scalafx.stage.FileChooser
import FoodCategory.*

class GUIController(db: FoodDatabase, userMgr: UserManager) {

  private val searchField = new TextField { promptText = "Search food..." }
  private val categoryChoice = new ChoiceBox[FoodCategory] { items = ObservableBuffer(FoodCategory.values.toSeq: _*) }
  private val userField = new TextField { promptText = "Active user name..." }

  private val table = new TableView[FoodItem](db.all) {
    columns ++= List(
      new TableColumn[FoodItem, String] {
        text = "Name"; prefWidth = 160
        cellValueFactory = c => new scalafx.beans.property.StringProperty(c.value.name)
      },
      new TableColumn[FoodItem, String] {
        text = "Category"; prefWidth = 120
        cellValueFactory = c => new scalafx.beans.property.StringProperty(c.value.category.toString)
      },
      new TableColumn[FoodItem, String] {
        text = "Details"; prefWidth = 420
        cellValueFactory = c => new scalafx.beans.property.StringProperty(c.value.displayInfo())
      }
    )
  }

  val root: BorderPane = new BorderPane {
    padding = Insets(10)
    top = new VBox(6,
      new HBox(6, searchField, new Button("Search") {
        onAction = _ => table.items = ObservableBuffer(db.searchFood(searchField.text.value))
      },
      categoryChoice, new Button("Filter") {
        onAction = _ => {
          val sel = categoryChoice.value.value
          if (sel != null) table.items = ObservableBuffer(db.filterByCategory(sel))
        }
      }),
      new HBox(6,
        new Button("Add Food"){ onAction = _ => onAddFood() },
        new Button("Import CSV"){ onAction = _ => onImport() },
        new Button("Export CSV"){ onAction = _ => onExport() },
        userField,
        new Button("Add User"){ onAction = _ => onAddUser() },
        new Button("Recommend"){ onAction = _ => onRecommend() },
        new Button("Reports"){ onAction = _ => onReports() }
      )
    )
    center = table
  }

  private def onAddFood(): Unit = {
    val dialog = new TextInputDialog(defaultValue = "Fruit,Apple,52,0.3,14,0.2,8.4"){
      headerText = "Enter: type,name,calories,protein,carbs,fats,extra"
      contentText = "Types: Fruit | Vegetable | ProteinFood"
    }
    dialog.showAndWait().foreach { s =>
      val p = s.split(",").map(_.trim)
      if (p.length == 7 && InputValidator.nonEmpty(p(0)) && InputValidator.nonEmpty(p(1))
          && InputValidator.positiveInt(p(2)) && InputValidator.positiveDouble(p(3))
          && InputValidator.positiveDouble(p(4)) && InputValidator.positiveDouble(p(5))
          && InputValidator.positiveDouble(p(6))) {
        val cal = p(2).toInt; val pro = p(3).toDouble; val carb = p(4).toDouble; val fat = p(5).toDouble; val extra = p(6).toDouble
        val item: Option[FoodItem] = p(0) match {
          case "Fruit"       => Some(new Fruit(p(1), cal, pro, carb, fat, extra))
          case "Vegetable"   => Some(new Vegetable(p(1), cal, pro, carb, fat, extra))
          case "ProteinFood" => Some(new ProteinFood(p(1), cal, pro, carb, fat, extra))
          case _ => None
        }
        item match {
          case Some(fi) => db.addFood(fi)
          case None     => UIHelper.error("Invalid type", "Use Fruit, Vegetable, or ProteinFood")
        }
      } else UIHelper.error("Invalid Input", "Please follow the format and ensure numbers are valid.")
    }
  }

  private def onImport(): Unit = {
    val fc = new FileChooser { title = "Import Foods CSV" }
    val f = fc.showOpenDialog(null)
    if (f != null) {
      val items = DataStorage.loadCSV(f)
      db.addAll(items)
      UIHelper.info("Import Complete", s"Imported ${items.size} items.")
    }
  }

  private def onExport(): Unit = {
    val fc = new FileChooser { title = "Export Foods CSV" }
    val f = fc.showSaveDialog(null)
    if (f != null) {
      DataStorage.saveCSV(f, db.all)
      UIHelper.info("Export Complete", s"Saved ${db.all.size} items.")
    }
  }

  private def onAddUser(): Unit = {
    val d = new TextInputDialog(defaultValue = "Alice,22,Moderate,HighProtein"){
      headerText = "Enter user: name,age,activity( Sedentary|Light|Moderate|Active ),pref( None|HighProtein|LowCarb|Vegetarian )"
    }
    d.showAndWait().foreach { s =>
      val p = s.split(",").map(_.trim)
      if (p.length == 4 && InputValidator.nonEmpty(p(0)) && InputValidator.positiveInt(p(1))) {
        val act = ActivityLevel.valueOf(p(2))
        val pref = DietPreference.valueOf(p(3))
        val u = User(p[0], p[1].toInt, act, pref)
        userMgr.add(u)
        userField.text = u.name
        UIHelper.info("User Added", s"Active user: ${u.name} (cal/day: ${u.dailyCalories})")
      } else UIHelper.error("Invalid Input", "Check format and values.")
    }
  }

  private def onRecommend(): Unit = {
    val name = userField.text.value
    userMgr.get(name) match {
      case Some(u) =>
        val recs = NutritionAdvisor.recommend(u, db).map(_.displayInfo()).mkString("\n")
        UIHelper.info("Recommendations", recs)
      case None => UIHelper.error("No User", "Enter an active user name and add the profile first.")
    }
  }

  private def onReports(): Unit = {
    val top = ReportGenerator.topByCalories(db, 5).map(_.displayInfo()).mkString("\n")
    UIHelper.info("Top by Calories", top)
  }
}
