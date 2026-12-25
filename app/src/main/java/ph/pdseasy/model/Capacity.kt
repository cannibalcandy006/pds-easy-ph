package ph.pdseasy.model

/** Rows available on the official main plus continuation sheets. */
object Capacity {
    const val CHILDREN = 33
    const val ELIGIBILITY = 31
    const val WORK_EXPERIENCE = 57
    const val VOLUNTARY_WORK = 38
    const val LEARNING_AND_DEVELOPMENT = 61
    const val OTHER_INFORMATION = 38
    const val REFERENCES = 3
    private const val EXTRA_EDUCATION_ROWS = 37

    /** One main row per level; every further row of a level uses a continuation row. */
    fun canAddEducation(rows: List<Education>, level: Level): Boolean =
        rows.none { it.level == level } || rows.size - rows.map { it.level }.distinct().size < EXTRA_EDUCATION_ROWS
}
