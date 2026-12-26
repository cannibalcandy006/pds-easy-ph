package ph.pdseasy.model

/** Input checks. They only warn: an incomplete or unusual draft can always be saved. */
// AMOUNT, PHONE, ID_NUMBER and CONTACT only choose the keyboard; they are never validated.
enum class Kind { TEXT, DATE, DATE_OR_PRESENT, YEAR, NUMBER, SALARY_GRADE, EMAIL, AMOUNT, PHONE, ID_NUMBER, CONTACT }

object Validation {
    /** Returns a warning for a typed value, or null if it is fine or unanswered. */
    fun problem(kind: Kind, value: String?): String? {
        val v = value?.trim() ?: return null
        if (v.isEmpty() || v.equals(NOT_APPLICABLE, ignoreCase = true)) return null
        return when (kind) {
            Kind.TEXT, Kind.AMOUNT, Kind.PHONE, Kind.ID_NUMBER, Kind.CONTACT -> null
            Kind.DATE -> "Use dd/mm/yyyy".takeIf { date(v) == null }
            Kind.DATE_OR_PRESENT -> "Use dd/mm/yyyy or Present".takeIf { !v.equals("Present", ignoreCase = true) && date(v) == null }
            Kind.YEAR -> "Use a 4-digit year".takeIf { !v.matches(Regex("(19|20)\\d{2}")) }
            Kind.NUMBER -> "Enter a number".takeIf { v.toDoubleOrNull()?.let { it >= 0 } != true }
            Kind.SALARY_GRADE -> "Use the format 00-0".takeIf { !v.matches(Regex("\\d{2}-\\d")) }
            Kind.EMAIL -> "Check the e-mail address".takeIf { !v.matches(Regex("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) }
        }
    }

    /** A sortable yyyymmdd number for a real dd/mm/yyyy date, otherwise null. */
    fun date(value: String?): Int? {
        val m = Regex("(\\d{2})/(\\d{2})/(\\d{4})").matchEntire(value?.trim() ?: return null) ?: return null
        val (d, mo, y) = m.destructured.toList().map { it.toInt() }
        val leap = y % 4 == 0 && (y % 100 != 0 || y % 400 == 0)
        val days = listOf(31, if (leap) 29 else 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
        if (y !in 1900..2100 || mo !in 1..12 || d !in 1..days[mo - 1]) return null
        return y * 10000 + mo * 100 + d
    }

    private val DATE_SO_FAR = Regex("\\d{0,2}|\\d{2}/\\d{0,2}|\\d{2}/\\d{2}/\\d{0,4}")

    /**
     * Adds the slashes while digits are typed at the end, so a number keyboard is enough, also when
     * finishing a partly typed date. Moving the cursor, deleting and editing inside are left as typed.
     */
    fun typeDate(before: String, typed: String): String {
        if (typed == before) return typed
        // A deletion: what is left is the start and the end of the old text. Never reformat it.
        if (typed.length < before.length &&
            typed.commonPrefixWith(before).length + typed.commonSuffixWith(before).length >= typed.length
        ) return typed
        if (!typed.startsWith(before) || !DATE_SO_FAR.matches(before)) return formatDate(typed)
        val added = typed.substring(before.length)
        if (added.isEmpty() || !added.all { it.isDigit() }) return typed
        val digits = typed.filter { it.isDigit() }
        if (digits.length > 8) return typed
        return listOf(digits.take(2), digits.drop(2).take(2), digits.drop(4)).filter { it.isNotEmpty() }.joinToString("/")
    }

    /** Lets dates be typed or pasted as eight digits. */
    fun formatDate(typed: String): String =
        if (typed.matches(Regex("\\d{8}"))) "${typed.take(2)}/${typed.substring(2, 4)}/${typed.drop(4)}" else typed
}
