import java.io.{File, FileReader, FileWriter}
import com.opencsv.{CSVReader, CSVWriter}
import scala.jdk.CollectionConverters._
import FoodCategory._

object DataStorage {
  def saveCSV(file: File, items: Seq[FoodItem]): Unit = {
    file.getParentFile match {
      case d if d != null && !d.exists() => d.mkdirs()
      case _ => ()
    }
    val writer = new CSVWriter(new FileWriter(file))
    try {
      writer.writeNext(Array("type","name","calories","protein","carbs","fats","extra"))
      items.foreach {
        case f: Fruit        => writer.writeNext(Array("Fruit", f.name, f.calories.toString, f.protein.toString, f.carbs.toString, f.fats.toString, f.vitaminC.toString))
        case v: Vegetable    => writer.writeNext(Array("Vegetable", v.name, v.calories.toString, v.protein.toString, v.carbs.toString, v.fats.toString, v.fiber.toString))
        case p: ProteinFood  => writer.writeNext(Array("ProteinFood", p.name, p.calories.toString, p.protein.toString, p.carbs.toString, p.fats.toString, p.iron.toString))
      }
    } finally writer.close()
  }

  def loadCSV(file: File): Seq[FoodItem] = {
    if (!file.exists()) return Seq.empty
    val reader = new CSVReader(new FileReader(file))
    try {
      val rows = reader.readAll().asScala.drop(1) // drop header
      rows.flatMap { row =>
        val cols = row.toList
        if (cols.length >= 7) {
          val tpe = cols(0); val name = cols(1)
          val cal = cols(2).toInt; val pro = cols(3).toDouble; val carb = cols(4).toDouble; val fat = cols(5).toDouble
          val extra = cols(6).toDouble
          tpe match {
            case "Fruit"       => Some(new Fruit(name, cal, pro, carb, fat, extra))
            case "Vegetable"   => Some(new Vegetable(name, cal, pro, carb, fat, extra))
            case "ProteinFood" => Some(new ProteinFood(name, cal, pro, carb, fat, extra))
            case _ => None
          }
        } else None
      }.toSeq
    } finally reader.close()
  }
}
