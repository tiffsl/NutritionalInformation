object InputValidator {
  def nonEmpty(s: String): Boolean = s != null && s.trim.nonEmpty
  def isInt(s: String): Boolean = s.matches("[-+]?\\d+")
  def isDouble(s: String): Boolean = s.matches("[-+]?\\d*\\.\\d+|[-+]?\\d+")
  def positiveDouble(s: String): Boolean = isDouble(s) && s.toDouble >= 0
  def positiveInt(s: String): Boolean = isInt(s) && s.toInt >= 0
}
