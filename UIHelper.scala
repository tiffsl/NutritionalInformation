import scalafx.scene.control.Alert
import scalafx.scene.control.Alert.AlertType

object UIHelper {
  def info(title: String, msg: String): Unit = new Alert(AlertType.Information) {
    headerText = title; contentText = msg
  }.showAndWait()

  def error(title: String, msg: String): Unit = new Alert(AlertType.Error) {
    headerText = title; contentText = msg
  }.showAndWait()
}
