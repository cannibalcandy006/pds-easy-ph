package ph.pdseasy

import org.junit.Assert.*
import org.junit.Test
import ph.pdseasy.model.*

class ReviewTest {
    private val empty = Profile("id", "Empty")

    @Test fun emptyDraftHasNotesInEveryPartAndIsNotChanged() {
        val notes = Review.notes(empty)
        assertEquals(Part.entries.toSet(), notes.map { it.part }.toSet())
        assertNull(empty.personalInformation.name.surname)
    }

    @Test fun notApplicableCountsAsAnswered() {
        val p = empty.copy(specialSkillsAndHobbies = listOf("N/A"))
        assertTrue(Review.notes(p).none { it.message.startsWith("SPECIAL SKILLS") })
    }

    @Test fun detailsAreNeededOnlyForYes() {
        fun notes(q: Questions) = Review.notes(empty.copy(questions = q)).map { it.message }
        assertFalse(notes(Questions(q35b = Answer(false))).any { it.startsWith("Question 35 b") })
        val yes = notes(Questions(q35b = Answer(true)))
        assertEquals(3, yes.count { it.startsWith("Question 35 b") })
    }

    @Test fun notApplicableWorkRowNeedsNoGovernmentServiceAnswer() {
        val row = WorkExperience("N/A", "N/A", "N/A", "N/A", "N/A", "N/A", "N/A")
        assertTrue(Review.notes(empty.copy(workExperience = listOf(row))).none { it.part == Part.WORK })
    }

    @Test fun typedCaseDoesNotMatter() {
        assertNull(Validation.problem(Kind.DATE_OR_PRESENT, "PRESENT"))
        assertNull(Validation.problem(Kind.DATE, "n/a"))
    }

    @Test fun datesOutOfOrderAreReported() {
        val p = empty.copy(workExperience = listOf(WorkExperience("02/01/2020", "01/01/2020")))
        assertTrue(Review.notes(p).any { "later than" in it.message })
    }
}
